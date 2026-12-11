using System;
using System.Collections.Generic;
using System.IO;
using System.Net;
using System.Net.Sockets;
using System.ServiceProcess;
using System.Text;
using System.Threading;
using System.Web.Script.Serialization;

namespace NexaCasaBridge {
  static class Program {
    static void Main() { ServiceBase.Run(new BridgeService()); }
  }
  public sealed class BridgeService : ServiceBase {
    private HttpListener listener;
    private Thread worker;
    private volatile bool stopping;
    private string token = "";
    public BridgeService() { ServiceName="NexaCasaBridge"; CanStop=true; CanShutdown=true; AutoLog=true; }
    protected override void OnStart(string[] args) {
      string config=Path.Combine(AppDomain.CurrentDomain.BaseDirectory,"nexa-casa.ini");
      if (!File.Exists(config)) throw new FileNotFoundException("Falta configuracion",config);
      foreach(string line in File.ReadAllLines(config))
        if(line.StartsWith("token=",StringComparison.OrdinalIgnoreCase)) token=line.Substring(6).Trim();
      if(token.Length<24) throw new InvalidOperationException("Token invalido.");
      stopping=false; listener=new HttpListener(); listener.Prefixes.Add("http://+:8766/"); listener.Start();
      worker=new Thread(ListenLoop); worker.IsBackground=true; worker.Start();
    }
    private void ListenLoop() {
      while(!stopping && listener!=null && listener.IsListening) {
        try { HttpListenerContext c=listener.GetContext(); ThreadPool.QueueUserWorkItem(delegate { Handle(c); }); }
        catch(HttpListenerException){break;} catch(ObjectDisposedException){break;}
      }
    }
    private void Handle(HttpListenerContext c) {
      try {
        if(!FixedEquals(token,c.Request.Headers["X-NEXA-TOKEN"])) { Reply(c,401,"{\\"error\\":\\"unauthorized\\"}"); return; }
        string p=c.Request.Url.AbsolutePath.Trim('/');
        if(p=="health") { Reply(c,200,"{\\"ok\\":true,\\"service\\":\\"NEXA CASA\\",\\"version\\":\\"1.0.0\\"}"); return; }
        if(p=="devices") { Reply(c,200,new JavaScriptSerializer().Serialize(Discover())); return; }
        string[] a=p.Split('/');
        if(a.Length==4 && a[0]=="roku" && (a[2]=="keypress" || a[2]=="launch")) {
          IPAddress ip;
          if(!IPAddress.TryParse(a[1],out ip) || ip.AddressFamily!=AddressFamily.InterNetwork) { Reply(c,400,"{\\"error\\":\\"invalid_ip\\"}"); return; }
          if(a[2]=="keypress") {
            string[] keys={"Home","Back","Up","Down","Left","Right","Select","Play","Rev","Fwd","Info","VolumeUp","VolumeDown","VolumeMute"};
            if(Array.IndexOf(keys,a[3])<0) { Reply(c,400,"{\\"error\\":\\"unsupported_key\\"}"); return; }
            RokuPost("http://"+a[1]+":8060/keypress/"+a[3]);
          } else {
            string[] apps={"Netflix","YouTube","PrimeVideo","DisneyPlus","Hulu"};
            string[] ids={"12","837","13","291097","2285"};
            int n=Array.IndexOf(apps,a[3]); if(n<0) { Reply(c,400,"{\\"error\\":\\"unsupported_app\\"}"); return; }
            RokuPost("http://"+a[1]+":8060/launch/"+ids[n]);
          }
          Reply(c,200,"{\\"ok\\":true}"); return;
        }
        Reply(c,404,"{\\"error\\":\\"not_found\\"}");
      } catch(Exception ex) { try { Reply(c,500,"{\\"error\\":\\"operation_failed\\",\\"detail\\":\\""+Safe(ex.Message)+"\\"}"); } catch {} }
    }
    private static List<Dictionary<string,string>> Discover() {
      List<Dictionary<string,string>> list=new List<Dictionary<string,string>>();
      UdpClient u=new UdpClient(0); u.Client.ReceiveTimeout=1200; u.EnableBroadcast=true;
      string q="M-SEARCH * HTTP/1.1\\r\\nHOST: 239.255.255.250:1900\\r\\nMAN: \\"ssdp:discover\\"\\r\\nMX: 1\\r\\nST: ssdp:all\\r\\n\\r\\n";
      byte[] b=Encoding.ASCII.GetBytes(q); u.Send(b,b.Length,new IPEndPoint(IPAddress.Parse("239.255.255.250"),1900));
      DateTime end=DateTime.UtcNow.AddMilliseconds(1800); HashSet<string> seen=new HashSet<string>(StringComparer.OrdinalIgnoreCase);
      while(DateTime.UtcNow<end) {
        try {
          IPEndPoint ep=new IPEndPoint(IPAddress.Any,0); string s=Encoding.UTF8.GetString(u.Receive(ref ep));
          string server=Header(s,"SERVER"), loc=Header(s,"LOCATION"), usn=Header(s,"USN"), addr=ep.Address.ToString();
          if(seen.Add(addr)) { Dictionary<string,string> d=new Dictionary<string,string>(); d["ip"]=addr;
            d["type"]=((server+" "+loc+" "+usn).IndexOf("roku",StringComparison.OrdinalIgnoreCase)>=0)?"roku":"upnp";
            d["server"]=server; d["location"]=loc; list.Add(d); }
        } catch(SocketException){break;}
      }
      u.Close(); return list;
    }
    private static string Header(string s,string name) {
      foreach(string l in s.Split(new string[]{"\\r\\n"},StringSplitOptions.None))
        if(l.StartsWith(name+":",StringComparison.OrdinalIgnoreCase)) return l.Substring(name.Length+1).Trim();
      return "";
    }
    private static void RokuPost(string url) { HttpWebRequest r=(HttpWebRequest)WebRequest.Create(url); r.Method="POST"; r.Timeout=2500; using(HttpWebResponse x=(HttpWebResponse)r.GetResponse()){} }
    private static bool FixedEquals(string a,string b) { if(a==null||b==null||a.Length!=b.Length)return false; int d=0; for(int i=0;i<a.Length;i++)d|=a[i]^b[i]; return d==0; }
    private static string Safe(string s) { return s.Replace("\\","/").Replace("\\"","'").Replace("\\r"," ").Replace("\\n"," "); }
    private static void Reply(HttpListenerContext c,int status,string body) {
      byte[] b=Encoding.UTF8.GetBytes(body); c.Response.StatusCode=status; c.Response.ContentType="application/json; charset=utf-8";
      c.Response.ContentLength64=b.Length; c.Response.OutputStream.Write(b,0,b.Length); c.Response.Close();
    }
    protected override void OnStop() { stopping=true; if(listener!=null){try{listener.Stop();listener.Close();}catch{}} if(worker!=null&&worker.IsAlive)worker.Join(2000); }
    protected override void OnShutdown(){OnStop();}
  }
}
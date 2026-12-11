#define AppName "NEXA CASA"
#define AppVersion "1.0.0"
[Setup]
AppId={{B4A8DDA9-61D3-4C21-A10E-7F8C6C9E1731}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher=ELEAZAR COMPANY
DefaultDirName={autopf}\NEXA CASA
DefaultGroupName=NEXA CASA
OutputDir=..\..\dist
OutputBaseFilename=NEXA-CASA-Windows-Installer-v1
ArchitecturesInstallIn64BitMode=x64
PrivilegesRequired=admin
DisableProgramGroupPage=yes
Compression=lzma2
SolidCompression=yes
WizardStyle=modern

[Files]
Source: "..\build\NexaCasaBridge.exe"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\build\nexa-casa.ini"; DestDir: "{app}"; Flags: onlyifdoesntexist uninsneveruninstall

[Dirs]
Name: "{app}"; Permissions: users-modify

[Run]
Filename: "{sys}\netsh.exe"; Parameters: "http add urlacl url=http://+:8766/ user=SYSTEM"; Flags: runhidden
Filename: "{sys}\netsh.exe"; Parameters: "advfirewall firewall add rule name=""NEXA CASA"" dir=in action=allow protocol=TCP localport=8766 profile=private"; Flags: runhidden
Filename: "{sys}\sc.exe"; Parameters: "create NexaCasaBridge binPath= ""{app}\NexaCasaBridge.exe"" start= auto DisplayName= ""NEXA CASA"" obj= LocalSystem"; Flags: runhidden
Filename: "{sys}\sc.exe"; Parameters: "description NexaCasaBridge ""Puente local de NEXA para dispositivos compatibles"""; Flags: runhidden
Filename: "{sys}\sc.exe"; Parameters: "start NexaCasaBridge"; Flags: runhidden

[UninstallRun]
Filename: "{sys}\sc.exe"; Parameters: "stop NexaCasaBridge"; Flags: runhidden
Filename: "{sys}\sc.exe"; Parameters: "delete NexaCasaBridge"; Flags: runhidden
Filename: "{sys}\netsh.exe"; Parameters: "http delete urlacl url=http://+:8766/"; Flags: runhidden
Filename: "{sys}\netsh.exe"; Parameters: "advfirewall firewall delete rule name=""NEXA CASA"""; Flags: runhidden

[Code]
procedure CurStepChanged(CurStep: TSetupStep);
var
  Token, F: String;
begin
  if CurStep = ssPostInstall then begin
    Token := GetMD5String(CreateGuidString + CreateGuidString + GetDateTimeString('yyyymmddhhnnss', '-', ':'));
    Token := Token + GetMD5String(CreateGuidString + CreateGuidString);
    F := ExpandConstant('{app}\nexa-casa.ini');
    SaveStringToFile(F, 'token=' + Token + #13#10, False);
  end;
end;
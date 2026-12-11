param([Parameter(Mandatory=$true)][string]$ConfigPath)
$token = [Guid]::NewGuid().ToString("N") + [Guid]::NewGuid().ToString("N")
Set-Content -LiteralPath $ConfigPath -Value ("token=" + $token) -Encoding ASCII

# @author Miklos (s240069) 
$ErrorActionPreference = "Stop"

Push-Location -Path "messaging-utilities-3.4"
.\build.ps1
Pop-Location

Push-Location -Path "DTUPayUser"
.\build.ps1
Pop-Location

Push-Location -Path "DTUPayToken"
.\build.ps1
Pop-Location

Push-Location -Path "DTUPayPayMng"
.\build.ps1
Pop-Location

Push-Location -Path "DTUPayServer"
.\build.ps1
Pop-Location

Push-Location -Path "DTUPayReportService"
.\build.ps1
Pop-Location
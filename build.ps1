$ErrorActionPreference = "Stop"

Push-Location -Path "messaging-utilities-3.4"
.\build.ps1
Pop-Location

Push-Location -Path "DTUPayUserToken"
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
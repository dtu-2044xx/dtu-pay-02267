# @author Miklos (s240069) 
$ErrorActionPreference = "Stop"

Push-Location -Path "messaging-utilities-3.4"
.\build.ps1
Pop-Location

Push-Location -Path "UserService"
.\build.ps1
Pop-Location

Push-Location -Path "TokenService"
.\build.ps1
Pop-Location

Push-Location -Path "PaymentService"
.\build.ps1
Pop-Location

Push-Location -Path "FacadeService"
.\build.ps1
Pop-Location

Push-Location -Path "ReportService"
.\build.ps1
Pop-Location
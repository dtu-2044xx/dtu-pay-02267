$ErrorActionPreference = "Stop"

.\build_deploy.ps1
Start-Sleep -Seconds 2
.\e2e-tests.ps1
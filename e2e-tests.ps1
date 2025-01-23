$ErrorActionPreference = "Stop"

Push-Location Client
.\mvnw.cmd test
Pop-Location
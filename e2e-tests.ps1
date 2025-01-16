$ErrorActionPreference = "Stop"

Push-Location DTUPayClient
.\mvnw.cmd test
Pop-Location
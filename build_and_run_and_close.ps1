 $ErrorActionPreference = "Stop"

 Push-Location -Path "messaging-utilities-3.4"

 .\mvnw.cmd install

 Pop-Location

 Push-Location -Path "DTUPayUserToken"

 .\mvnw.cmd package

 docker compose build user-token-service

 Pop-Location

 Push-Location -Path "DTUPayServer"

 .\mvnw.cmd package

 docker compose build

 docker compose up --force-recreate --detach

 docker image prune -f
 Pop-Location

 Start-Sleep -Seconds 2

 Push-Location DTUPayClient
 .\mvnw.cmd test
 Pop-Location

 Push-Location -Path "DTUPayServer"
 docker compose down
 Pop-Location
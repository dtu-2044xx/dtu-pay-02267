# @author Miklos (s240069)
$ErrorActionPreference = "Stop"

Push-Location -Path "FacadeService"
docker compose down
Pop-Location
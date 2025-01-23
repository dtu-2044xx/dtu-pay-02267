# @author Miklos (s240069)
$ErrorActionPreference = "Stop"

Push-Location -Path "DTUPayServer"
docker compose down
Pop-Location
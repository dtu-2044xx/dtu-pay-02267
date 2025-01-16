$ErrorActionPreference = "Stop"

Push-Location -Path "DTUPayServer"
docker compose up --force-recreate --detach
docker image prune -f
Pop-Location
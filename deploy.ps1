$ErrorActionPreference = "Stop"

Push-Location -Path "FacadeService"
docker compose up --detach
docker image prune -f
Pop-Location
$ErrorActionPreference = "Stop"

docker compose up --detach
docker image prune -f
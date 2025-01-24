$ErrorActionPreference = "Stop"

.\mvnw.cmd package

docker build -t token:latest .


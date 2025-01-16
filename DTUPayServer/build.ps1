$ErrorActionPreference = "Stop"

.\mvnw.cmd package

docker build -t dtu-pay-server:latest .
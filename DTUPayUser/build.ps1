$ErrorActionPreference = "Stop"

.\mvnw.cmd package

docker build -t user:latest .


$ErrorActionPreference = "Stop"

.\mvnw.cmd package

docker build -t payment:latest .


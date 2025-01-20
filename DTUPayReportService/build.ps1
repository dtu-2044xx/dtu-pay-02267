$ErrorActionPreference = "Stop"

.\mvnw.cmd package

docker build -t report:latest .


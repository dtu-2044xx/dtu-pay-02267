# @author Miklos (s240069)

$ErrorActionPreference = "Stop"

.\mvnw.cmd package

docker build -t token:latest .


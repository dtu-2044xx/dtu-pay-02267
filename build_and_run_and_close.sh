#!/bin/bash

set -e

pushd DTUPayServer

mvn package

docker compose build

docker compose up --force-recreate --detach

docker image prune -f
popd

sleep 2

pushd DTUPayClient
mvn test
popd

pushd DTUPayServer
docker compose down
popd
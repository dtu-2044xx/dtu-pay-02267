#!/bin/bash

set -e

pushd messaging-utilities-3.4

mvn install

popd

pushd DTUPayUserToken

mvn package

docker compose build user-token-service

popd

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
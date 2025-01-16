#!/bin/bash

set -e

pushd DTUPayServer
docker compose up --force-recreate --detach
docker image prune -f
popd
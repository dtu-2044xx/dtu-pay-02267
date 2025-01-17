#!/bin/bash

set -e

pushd DTUPayServer
docker compose up --detach
docker image prune -f
popd
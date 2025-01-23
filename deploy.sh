#!/bin/bash

set -e

pushd FacadeService
docker compose up --detach
docker image prune -f
popd
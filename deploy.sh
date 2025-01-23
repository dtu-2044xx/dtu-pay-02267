#!/bin/bash

set -e

docker compose up --detach
docker image prune -f
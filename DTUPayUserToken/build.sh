#!/bin/bash
set -e

mvn package

docker build -t user-token:latest .
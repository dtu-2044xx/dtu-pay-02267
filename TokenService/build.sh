#!/bin/bash
set -e

mvn package

docker build -t token:latest .
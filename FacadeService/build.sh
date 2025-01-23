#!/bin/bash
set -e

mvn package

docker build -t dtu-pay-server:latest .
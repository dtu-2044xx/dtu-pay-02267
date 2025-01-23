#!/bin/bash
set -e

mvn package

docker build -t payment:latest .
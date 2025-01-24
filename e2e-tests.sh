#!/bin/bash

set -e

pushd Client
mvn test
popd
#!/bin/bash

set -e

pushd DTUPayClient
mvn test
popd
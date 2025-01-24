#!/bin/bash
set -e

/bin/bash build_deploy.sh
sleep 2
/bin/bash e2e-tests.sh
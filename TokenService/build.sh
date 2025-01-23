# @author Miklos (s240069)

#!/bin/bash
set -e

mvn package

docker build -t token:latest .
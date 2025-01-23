# @author Miklos (s240069)
#!/bin/bash

set -e

pushd messaging-utilities-3.4
/bin/bash build.sh
popd

pushd UserService
/bin/bash build.sh
popd

pushd TokenService
/bin/bash build.sh
popd

pushd PaymentService
/bin/bash build.sh
popd

pushd FacadeService
/bin/bash build.sh
popd

pushd ReportService
/bin/bash build.sh
popd
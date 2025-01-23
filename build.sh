# @author Miklos (s240069)
#!/bin/bash

set -e

pushd messaging-utilities-3.4
/bin/bash build.sh
popd

pushd DTUPayUser
/bin/bash build.sh
popd

pushd DTUPayToken
/bin/bash build.sh
popd

pushd DTUPayPayMng
/bin/bash build.sh
popd

pushd DTUPayServer
/bin/bash build.sh
popd

pushd DTUPayReportService
/bin/bash build.sh
popd
#!/bin/bash
set -e
echo "=== Shadow full source install ==="
chmod +x INSTALL_P0.sh INSTALL_P1.sh INSTALL_P2.sh INSTALL_P3.sh APPLY_SHADOW.sh 2>/dev/null || true
./INSTALL_P0.sh
./INSTALL_P1.sh
./INSTALL_P2.sh
./INSTALL_P3.sh
./APPLY_SHADOW.sh
echo "=== Done. Build with: ./CompileJS.sh or ./gradlew runclient ==="

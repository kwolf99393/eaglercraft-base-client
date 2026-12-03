#!/bin/bash
# Run this in your Codespace to fix the Java version problem and rebuild correctly

set -e

echo "=== Installing Java 17 (required for this project) ==="
sudo apt-get update -qq
sudo apt-get install -y -qq openjdk-17-jdk

echo "=== Switching to Java 17 ==="
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH

java -version

echo "=== Making scripts executable ==="
chmod +x gradlew CompileEPK.sh CompileJS.sh MakeOfflineDownload.sh

echo "=== Compiling EPK ==="
./CompileEPK.sh

echo "=== Compiling JavaScript (this takes several minutes) ==="
./CompileJS.sh

echo "=== Making offline download ==="
./MakeOfflineDownload.sh

echo ""
echo "=== DONE ==="
echo "Download the HTML from the javascript/ folder"
ls -la javascript/*.html

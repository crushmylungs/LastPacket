#!/bin/bash
set -e
cd "$(dirname "$0")"
if jdk=$(/usr/libexec/java_home -v 21 -F 2>/dev/null); then
    export PATH="$jdk/bin:$PATH"
fi
mkdir -p build
javac --release 21 -encoding UTF-8 -cp 'lib/*' -d build src/packet/*.java
if ! java -XstartOnFirstThread --enable-native-access=ALL-UNNAMED -Djava.awt.headless=true -cp 'build:lib/*' packet.Main; then
    exec java -cp 'build:lib/*' packet.StandardWindow
fi

#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
: "${TOTEM_COMPILE_CLASSPATH:?Set the classpath to the patched Minecraft client, NeoForge and its libraries, MixinExtras, CPM, and My Totem Doll}"
java_bin=${JAVA_HOME:+$JAVA_HOME/bin/}
staging=$(mktemp -d)
trap 'rm -rf "$staging"' EXIT
mapfile -d '' -t sources < <(find src/main/java -name '*.java' -print0)
"${java_bin}javac" --release 25 -encoding UTF-8 -proc:none \
    -cp "$TOTEM_COMPILE_CLASSPATH" -d "$staging" "${sources[@]}"
mkdir -p build/libs
"${java_bin}jar" --create --file build/libs/cpm-for-my-totem-dolls-1.1.0-mc26.1.2-neoforge.jar \
    -C "$staging" . -C src/main/resources . LICENSE

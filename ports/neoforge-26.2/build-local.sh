#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${TOTEM_COMPILE_CLASSPATH:?Set the compile classpath to NeoForge 26.2.0.95, its patched Minecraft client and Java libraries, CPM, My Totem Doll and MixinExtras.}"
JDK=${JAVA_HOME:+$JAVA_HOME/bin/}
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir -p build/libs
mapfile -d '' -t files < <(find src/main/java -name '*.java' -print0 | sort -z)
"${JDK}javac" -encoding UTF-8 --release 25 -proc:none -cp "$TOTEM_COMPILE_CLASSPATH" -d "$tmp" "${files[@]}"
"${JDK}jar" --create --file build/libs/cpm-for-my-totem-dolls-1.1.0-mc26.2-neoforge.jar -C "$tmp" . -C src/main/resources . LICENSE

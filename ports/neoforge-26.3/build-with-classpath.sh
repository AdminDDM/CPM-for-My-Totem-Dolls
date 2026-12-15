#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${JAVA_HOME:?Set JAVA_HOME to JDK 25}"
: "${NEOFORGE_CLASSPATH:?Set the classpath to the patched Minecraft 26.3 client, NeoForge 26.3.0.119 universal jar and runtime libraries}"
: "${CPM_JAR:?Set the path to Customizable Player Models NeoForge 0.6.28a}"
: "${MTD_JAR:?Set the path to My Totem Doll NeoForge 2.7.1}"
: "${MIXIN_EXTRAS_JAR:?Set the path to MixinExtras 0.5.5}"
out=build/local-neoforge
mkdir -p "$out/classes"
mapfile -t sources < <(find src/main/java -name '*.java' -type f | sort)
"$JAVA_HOME/bin/javac" --release 25 -proc:none -encoding UTF-8 -cp "$NEOFORGE_CLASSPATH:$CPM_JAR:$MTD_JAR:$MIXIN_EXTRAS_JAR" -d "$out/classes" "${sources[@]}"
"$JAVA_HOME/bin/jar" --create --file "$out/cpm-for-my-totem-dolls-1.1.0-mc26.3-neoforge.jar" -C "$out/classes" . -C src/main/resources . LICENSE

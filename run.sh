#!/usr/bin/env bash
# Compiles and starts the program with the JDK only (Java 17 or newer).
set -e
cd "$(dirname "$0")"
mkdir -p out/main
find src/main/java -name '*.java' > out/sources.txt
javac --release 17 -encoding UTF-8 -d out/main @out/sources.txt
exec java -cp out/main com.todolist.app.Main

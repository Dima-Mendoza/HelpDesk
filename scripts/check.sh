#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p out
find src/main/java -name '*.java' > out/sources.txt
printf '%s\n' src/test/java/ru/edu/campus/SmokeChecks.java >> out/sources.txt
javac --release 17 -encoding UTF-8 -d out @out/sources.txt
java -cp out ru.edu.campus.SmokeChecks

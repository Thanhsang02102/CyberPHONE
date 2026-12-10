#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/../.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
find backend/src/main/java ../../QA_TEST_ONLY_STUBS -name '*.java' > "$classes/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -source 21 -target 21 -encoding UTF-8 -d "$classes" @"$classes/sources" tests/code0078/Code0078WriterProbe.java tests/code0080/Code0080CancelProbe.java
java -cp "$classes" Code0078WriterProbe
java -cp "$classes" Code0080CancelProbe

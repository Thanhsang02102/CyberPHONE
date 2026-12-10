#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/../.."
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
find backend/src/main/java ../../QA_TEST_ONLY_STUBS -name '*.java' > "$classes/sources"
java -m jdk.compiler/com.sun.tools.javac.Main -source 21 -target 21 -encoding UTF-8 -d "$classes" @"$classes/sources" tests/code0081/Code0081ReadProbe.java
java -cp "$classes" Code0081ReadProbe

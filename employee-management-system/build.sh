#!/usr/bin/env bash
# Compile, test and (optionally) run without Maven.  Usage: ./build.sh [run]
set -e
rm -rf out && mkdir -p out/main out/test
javac -d out/main $(find src/main -name '*.java')
javac -cp out/main -d out/test $(find src/test -name '*.java')
java -cp out/main:out/test com.ems.EmployeeServiceTest
[ "$1" = "run" ] && java -cp out/main com.ems.Main

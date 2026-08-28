#!/bin/bash
# Compiles the project and packages it as a runnable JAR.
set -e
cd "$(dirname "$0")"

rm -rf bin dist
mkdir -p bin dist

find src -name "*.java" > sources.txt
javac -d bin -encoding UTF-8 @sources.txt

echo "Main-Class: com.medicalai.Main" > manifest.txt
jar cfm dist/medical-ai-diagnosis.jar manifest.txt -C bin .

echo "Build complete: dist/medical-ai-diagnosis.jar"

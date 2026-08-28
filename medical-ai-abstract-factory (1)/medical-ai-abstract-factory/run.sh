#!/bin/bash
# Runs the pre-built JAR. Run build.sh first if dist/medical-ai-diagnosis.jar does not exist.
set -e
cd "$(dirname "$0")"

if [ ! -f dist/medical-ai-diagnosis.jar ]; then
  echo "JAR not found, building first..."
  ./build.sh
fi

java -jar dist/medical-ai-diagnosis.jar

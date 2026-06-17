#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$ROOT_DIR/build"
CLASSES_DIR="$BUILD_DIR/classes"
DIST_DIR="$ROOT_DIR/dist"
JAR_FILE="$DIST_DIR/RSA-Key-Generator.jar"

command -v javac >/dev/null 2>&1 || {
  echo "Error: javac was not found. Install JDK 17 or newer." >&2
  exit 1
}

rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR" "$DIST_DIR"

find "$ROOT_DIR/src" -name '*.java' -print0 \
  | xargs -0 javac --release 17 -encoding UTF-8 -d "$CLASSES_DIR"

cat > "$BUILD_DIR/MANIFEST.MF" <<MANIFEST
Manifest-Version: 1.0
Main-Class: com.keygenerator.app.RsaKeyGeneratorApp
Implementation-Title: RSA Key Generator
Implementation-Version: 1.0.0
MANIFEST

jar --create --file "$JAR_FILE" --manifest "$BUILD_DIR/MANIFEST.MF" -C "$CLASSES_DIR" .
echo "Built: $JAR_FILE"

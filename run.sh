#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_FILE="$ROOT_DIR/dist/RSA-Key-Generator.jar"

command -v java >/dev/null 2>&1 || {
  echo "Java was not found. Install it with: sudo apt install openjdk-17-jre" >&2
  exit 1
}

if [[ ! -f "$JAR_FILE" ]]; then
  "$ROOT_DIR/build.sh"
fi

exec java -jar "$JAR_FILE"

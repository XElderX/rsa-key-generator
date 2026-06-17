#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="$HOME/.local/share/rsa-key-generator"
BIN_DIR="$HOME/.local/bin"
DESKTOP_DIR="$HOME/.local/share/applications"
ICON_DIR="$HOME/.local/share/icons/hicolor/scalable/apps"

command -v java >/dev/null 2>&1 || {
  echo "Java was not found. Install it first:" >&2
  echo "  sudo apt update && sudo apt install openjdk-17-jre" >&2
  exit 1
}

if [[ ! -f "$ROOT_DIR/dist/RSA-Key-Generator.jar" ]]; then
  command -v javac >/dev/null 2>&1 || {
    echo "The prebuilt JAR is missing and javac is unavailable." >&2
    echo "Install a JDK: sudo apt install openjdk-17-jdk" >&2
    exit 1
  }
  "$ROOT_DIR/build.sh"
fi

mkdir -p "$APP_DIR" "$BIN_DIR" "$DESKTOP_DIR" "$ICON_DIR"
install -m 0644 "$ROOT_DIR/dist/RSA-Key-Generator.jar" "$APP_DIR/RSA-Key-Generator.jar"
install -m 0644 "$ROOT_DIR/assets/rsa-key-generator.svg" "$ICON_DIR/rsa-key-generator.svg"

cat > "$BIN_DIR/rsa-key-generator" <<LAUNCHER
#!/usr/bin/env bash
exec java -jar "$APP_DIR/RSA-Key-Generator.jar"
LAUNCHER
chmod 0755 "$BIN_DIR/rsa-key-generator"

cat > "$DESKTOP_DIR/rsa-key-generator.desktop" <<DESKTOP
[Desktop Entry]
Type=Application
Name=RSA Key Generator
Comment=Generate RSA public and private keys offline
Exec=$BIN_DIR/rsa-key-generator
Icon=rsa-key-generator
Terminal=false
Categories=Utility;Security;
StartupNotify=true
DESKTOP
chmod 0644 "$DESKTOP_DIR/rsa-key-generator.desktop"

command -v update-desktop-database >/dev/null 2>&1 && update-desktop-database "$DESKTOP_DIR" >/dev/null 2>&1 || true
command -v gtk-update-icon-cache >/dev/null 2>&1 && gtk-update-icon-cache -f "$HOME/.local/share/icons/hicolor" >/dev/null 2>&1 || true

echo "RSA Key Generator installed successfully."
echo "Open it from your applications menu or run: rsa-key-generator"
if [[ ":$PATH:" != *":$BIN_DIR:"* ]]; then
  echo "Note: $BIN_DIR is not currently in PATH. You can still launch it from the applications menu."
fi

#!/usr/bin/env bash
set -euo pipefail
rm -rf "$HOME/.local/share/rsa-key-generator"
rm -f "$HOME/.local/bin/rsa-key-generator"
rm -f "$HOME/.local/share/applications/rsa-key-generator.desktop"
rm -f "$HOME/.local/share/icons/hicolor/scalable/apps/rsa-key-generator.svg"
command -v update-desktop-database >/dev/null 2>&1 \
  && update-desktop-database "$HOME/.local/share/applications" >/dev/null 2>&1 || true
echo "RSA Key Generator uninstalled."

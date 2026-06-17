# RSA Key Generator

An offline Java desktop app for generating RSA key pairs locally on your computer.

## What it does

- Generates RSA key pairs in `2048`, `3072`, or `4096` bits
- Exports the public key in X.509 PEM format
- Exports the private key in PKCS#8 PEM format
- Lets you copy either key to the clipboard
- Saves both keys as timestamped `.pem` files
- Attempts to set private-key files to owner-only permissions on Linux
- Works without network access or third-party dependencies

## Screenshots

Add screenshots here if you want to publish the project on GitHub.

## Requirements

- Linux or another desktop environment with Java support
- Java 17 or newer
- `javac` is required only if you want to build from source

On Ubuntu/Debian:

```bash
sudo apt update
sudo apt install openjdk-17-jre
```

If you want to build the app from source:

```bash
sudo apt install openjdk-17-jdk
```

## Quick Start

If you already have the project folder, install it with:

```bash
chmod +x install.sh
./install.sh
```

After installation, launch it from:

- Your applications menu
- Or a terminal with:

```bash
rsa-key-generator
```

If your shell does not find the command immediately, open a new terminal session first.

## Run Without Installing

You can run the packaged application directly from the project folder:

```bash
chmod +x run.sh
./run.sh
```

Or launch the JAR manually:

```bash
java -jar dist/RSA-Key-Generator.jar
```

## Build From Source

If you want to rebuild the application yourself:

```bash
chmod +x build.sh
./build.sh
```

The built artifact is created at:

```text
dist/RSA-Key-Generator.jar
```

## How To Use

1. Open the app.
2. Choose an RSA size.
3. Click **Generate key pair**.
4. Review the public and private keys in the tabs.
5. Use the copy buttons if you need to paste the keys elsewhere.
6. Click **Save both PEM files** to export them to a folder.

The app saves files with names like:

- `rsa-public-YYYYMMDD-HHMMSS.pem`
- `rsa-private-YYYYMMDD-HHMMSS.pem`

## Menu Installation

The installer places a launcher in:

```text
~/.local/bin/rsa-key-generator
```

It also adds a desktop entry so you can open the app from the Ubuntu applications menu.

To uninstall:

```bash
chmod +x uninstall.sh
./uninstall.sh
```

## File Formats

- Public key: X.509 `SubjectPublicKeyInfo`, wrapped as `-----BEGIN PUBLIC KEY-----`
- Private key: PKCS#8, wrapped as `-----BEGIN PRIVATE KEY-----`

These formats are widely compatible with Java, OpenSSL, PHP, Node.js, Python, and many API integrations.

## Security Notes

- The private key is generated as plain PEM text.
- Treat it as secret material.
- Do not commit it to source control.
- Do not paste it into chats, tickets, or logs.
- Store exported private keys with restrictive permissions whenever possible.

## Project Layout

```text
install.sh     # Installs the app locally for the current user
run.sh         # Launches the packaged app from the project folder
build.sh       # Compiles the Java source and creates the runnable JAR
uninstall.sh   # Removes the local install
src/           # Java source code
dist/          # Built JAR output
assets/        # Application icon and related files
```

## License

Add your license here before publishing to GitHub.

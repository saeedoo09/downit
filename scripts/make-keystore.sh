#!/usr/bin/env bash
# One-time: creates the Downit signing key and prints the GitHub Secrets to set.
# Keep downit.jks and the passwords somewhere safe: if they are lost, installed
# copies can no longer be updated. NEVER commit the .jks (it is git-ignored).
set -euo pipefail

OUT="${1:-downit.jks}"
ALIAS="downit"
read -rsp "Choose a keystore password (min 8 chars): " PASS; echo
keytool -genkeypair -keystore "$OUT" -storetype PKCS12 -alias "$ALIAS" \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass "$PASS" -keypass "$PASS" -dname "CN=Downit"

B64=$(base64 -w0 "$OUT" 2>/dev/null || base64 "$OUT" | tr -d '\n')
echo
echo "Run these (needs the GitHub CLI, logged in) from the repository folder:"
echo "  gh secret set KEYSTORE_BASE64 --body '$B64'"
echo "  gh secret set SIGNING_STORE_PASSWORD --body '$PASS'"
echo "  gh secret set SIGNING_KEY_ALIAS --body '$ALIAS'"
echo "  gh secret set SIGNING_KEY_PASSWORD --body '$PASS'"

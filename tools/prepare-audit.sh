#!/usr/bin/env bash
set -euo pipefail

REPO="JHayDEr21/KIRI-Browser"
WORKFLOW="build-apk.yml"
BRANCH="main"
PACKAGE_ID="com.frostbrowser.app"
AUDIT_DIR="/tmp/bluma-audit"
WAYDROID_ADB="192.168.240.112:5555"

require_cmd() {
  local cmd="$1"
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Error: '$cmd' is not installed or not in PATH." >&2
    exit 1
  fi
}

require_cmd gh
require_cmd adb
require_cmd waydroid

if ! gh auth status >/dev/null 2>&1; then
  echo "Error: GitHub CLI is not authenticated. Run: gh auth login -p https -h github.com -w" >&2
  exit 1
fi

rm -rf "$AUDIT_DIR"
mkdir -p "$AUDIT_DIR"

echo "==> Downloading latest x86_64 APK from 'nightly' release ($REPO)..."
if ! gh release download nightly \
  --repo "$REPO" \
  --pattern "*x86_64*.apk" \
  --dir "$AUDIT_DIR" \
  --clobber >/dev/null 2>&1; then
  echo "==> 'nightly' release not ready; falling back to latest successful '$WORKFLOW' artifact..."
  RUN_ID="$(gh run list \
    --repo "$REPO" \
    --workflow "$WORKFLOW" \
    --branch "$BRANCH" \
    --status success \
    --limit 1 \
    --json databaseId \
    --jq '.[0].databaseId // ""')"
  if [[ -z "$RUN_ID" ]]; then
    echo "Error: No successful workflow runs found for '$WORKFLOW' on '$BRANCH'." >&2
    exit 1
  fi
  gh run download "$RUN_ID" --repo "$REPO" --dir "$AUDIT_DIR"
fi

APK_PATH="$(find "$AUDIT_DIR" -type f -name '*x86_64*.apk' | head -n 1 || true)"
if [[ -z "$APK_PATH" ]]; then
  echo "Error: No *x86_64*.apk found in '$AUDIT_DIR'." >&2
  exit 1
fi
echo "    APK ready: $APK_PATH ($(du -h "$APK_PATH" | cut -f1))"

echo "==> Checking waydroid-container service..."
if ! systemctl is-active --quiet waydroid-container; then
  echo "Error: waydroid-container service is not active. Start it with: sudo systemctl enable --now waydroid-container" >&2
  exit 1
fi

if ! waydroid status 2>/dev/null | grep -qiE 'Session:\s*RUNNING'; then
  echo "==> Starting Waydroid session in background..."
  nohup waydroid session start >/dev/null 2>&1 &
  for _ in $(seq 1 30); do
    if waydroid status 2>/dev/null | grep -qiE 'Session:\s*RUNNING'; then
      break
    fi
    sleep 1
  done
fi

if ! waydroid status 2>/dev/null | grep -qiE 'Session:\s*RUNNING'; then
  echo "Error: Waydroid session did not reach RUNNING state." >&2
  waydroid status || true
  exit 1
fi

echo "==> Connecting ADB exclusively to Waydroid ($WAYDROID_ADB)..."
adb disconnect "$WAYDROID_ADB" >/dev/null 2>&1 || true
for _ in $(seq 1 15); do
  OUT="$(adb connect "$WAYDROID_ADB" 2>&1 || true)"
  if echo "$OUT" | grep -qiE "connected to $WAYDROID_ADB|already connected to $WAYDROID_ADB"; then
    break
  fi
  if echo "$OUT" | grep -qi "failed to authenticate"; then
    break
  fi
  sleep 1
done

STATE="$(adb devices | awk -v dev="$WAYDROID_ADB" '$1 == dev {print $2; exit}')"
if [[ "$STATE" == "unauthorized" ]]; then
  echo "Error: Waydroid ADB ($WAYDROID_ADB) is 'unauthorized'." >&2
  echo "Open Waydroid (waydroid show-full-ui), check 'Always allow from this computer', tap 'Allow', and re-run ./tools/prepare-audit.sh." >&2
  exit 1
fi
if [[ "$STATE" != "device" ]]; then
  adb -s "$WAYDROID_ADB" wait-for-device
fi

echo "==> Installing APK onto Waydroid..."
adb -s "$WAYDROID_ADB" install -r "$APK_PATH"

echo "==> Launching Bluma ($PACKAGE_ID) on Waydroid..."
COMPONENT="$(adb -s "$WAYDROID_ADB" shell cmd package resolve-activity --brief \
  -a android.intent.action.MAIN -c android.intent.category.LAUNCHER "$PACKAGE_ID" 2>/dev/null \
  | tail -n 1 | tr -d '\r' || true)"

if [[ "$COMPONENT" == "$PACKAGE_ID/"* ]]; then
  adb -s "$WAYDROID_ADB" shell am start -n "$COMPONENT"
else
  adb -s "$WAYDROID_ADB" shell monkey -p "$PACKAGE_ID" -c android.intent.category.LAUNCHER 1
fi

echo "==> Waydroid audit environment ready."

#!/usr/bin/env bash
set -euo pipefail

REPO="JHayDEr21/KIRI-Browser"
WORKFLOW="build-apk.yml"
BRANCH="main"
PACKAGE_ID="com.frostbrowser.app"
DOWNLOAD_DIR="/tmp/bluma-linux-apk"

require_cmd() {
  local cmd="$1"
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Error: '$cmd' is not installed or not in PATH." >&2
    exit 1
  fi
}

require_cmd gh
require_cmd waydroid

if ! gh auth status >/dev/null 2>&1; then
  echo "Error: GitHub CLI is not authenticated. Run: gh auth login -p https -h github.com -w" >&2
  exit 1
fi

echo "==> Fetching latest '$WORKFLOW' run on '$BRANCH' ($REPO)..."
RUN_INFO="$(gh run list \
  --repo "$REPO" \
  --workflow "$WORKFLOW" \
  --branch "$BRANCH" \
  --limit 1 \
  --json databaseId,status \
  --jq '.[0] | "\(.databaseId) \(.status)"')"

if [[ -z "$RUN_INFO" || "$RUN_INFO" == " " ]]; then
  echo "Error: No workflow runs found for '$WORKFLOW' on branch '$BRANCH' in '$REPO'." >&2
  exit 1
fi

read -r RUN_ID STATUS <<<"$RUN_INFO"
echo "    Run ID: $RUN_ID | Status: $STATUS"

if [[ "$STATUS" == "in_progress" || "$STATUS" == "queued" ]]; then
  echo "==> Build still running. Waiting live with gh run watch..."
  gh run watch "$RUN_ID" --repo "$REPO" --exit-status
else
  CONCLUSION="$(gh run view "$RUN_ID" --repo "$REPO" --json conclusion --jq '.conclusion // ""')"
  if [[ -n "$CONCLUSION" && "$CONCLUSION" != "success" ]]; then
    echo "Error: Latest build ($RUN_ID) finished with conclusion '$CONCLUSION' instead of 'success'." >&2
    exit 1
  fi
fi

rm -rf "$DOWNLOAD_DIR"
mkdir -p "$DOWNLOAD_DIR"

echo "==> Downloading artifacts for run $RUN_ID to $DOWNLOAD_DIR..."
gh run download "$RUN_ID" --repo "$REPO" --dir "$DOWNLOAD_DIR"

APK_PATH="$(find "$DOWNLOAD_DIR" -type f -name '*x86_64*.apk' | head -n 1 || true)"
if [[ -z "$APK_PATH" ]]; then
  APK_PATH="$(find "$DOWNLOAD_DIR" -type f -name '*x86*.apk' | head -n 1 || true)"
fi

if [[ -z "$APK_PATH" ]]; then
  echo "Error: No *x86_64*.apk or *x86*.apk found inside '$DOWNLOAD_DIR'." >&2
  echo "Tip: Ensure app/build.gradle.kts & .github/workflows/build-apk.yml output an x86_64 split APK (or install libhoudini/libndk in Waydroid)." >&2
  exit 1
fi

echo "    Found APK: $APK_PATH ($(du -h "$APK_PATH" | cut -f1))"

echo "==> Checking Waydroid session status..."
WAYDROID_STATUS="$(waydroid status 2>&1 || true)"
if ! echo "$WAYDROID_STATUS" | grep -qiE 'Session:\s*RUNNING'; then
  echo "Error: Waydroid session is not running." >&2
  echo "$WAYDROID_STATUS" >&2
  echo "Start Waydroid first with: waydroid session start  (or: waydroid show-full-ui)" >&2
  exit 1
fi

echo "==> Installing APK into Waydroid..."
waydroid app install "$APK_PATH"

echo "==> Launching Bluma ($PACKAGE_ID)..."
waydroid app launch "$PACKAGE_ID"

echo "==> Done! Bluma installed and launched in Waydroid."

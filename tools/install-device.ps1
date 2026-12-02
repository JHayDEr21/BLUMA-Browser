param(
    [string]$Repo = "JHayDEr21/KIRI-Browser",
    [string]$Workflow = "build-apk.yml",
    [string]$Branch = "main",
    [string]$PackageId = "com.frostbrowser.app"
)

$ErrorActionPreference = "Stop"

# Refresh PATH so newly installed gh / adb are available without restarting the shell
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" +
            [System.Environment]::GetEnvironmentVariable("Path", "User")

function Require-Tool {
    param([string]$Name, [string]$WingetId)
    if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
        throw "Command '$Name' not found. Install it with: winget install --id $WingetId -e"
    }
}

Require-Tool -Name "gh" -WingetId "GitHub.cli"
Require-Tool -Name "adb" -WingetId "Google.PlatformTools"

# Verify GitHub CLI authentication
& gh auth status *> $null
if ($LASTEXITCODE -ne 0) {
    throw "GitHub CLI is not authenticated. Run: gh auth login -p https -h github.com -w"
}

Write-Host "==> Fetching latest '$Workflow' run on '$Branch' ($Repo)..." -ForegroundColor Cyan
$runJson = & gh run list --repo $Repo --workflow $Workflow --branch $Branch --limit 1 --json databaseId,status,conclusion 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Failed to list workflow runs: $runJson"
}

$runs = $runJson | ConvertFrom-Json
if (-not $runs -or $runs.Count -eq 0) {
    throw "No workflow runs found for '$Workflow' on branch '$Branch' in '$Repo'."
}

$latest = $runs[0]
$runId = $latest.databaseId
$status = $latest.status
$conclusion = $latest.conclusion

Write-Host "    Run ID: $runId | Status: $status" -ForegroundColor Gray

if ($status -in @("in_progress", "queued", "waiting")) {
    Write-Host "==> Build still running. Waiting live with gh run watch..." -ForegroundColor Yellow
    & gh run watch $runId --repo $Repo --exit-status
    if ($LASTEXITCODE -ne 0) {
        throw "Cloud build $runId failed on GitHub Actions."
    }
} elseif ($conclusion -and $conclusion -ne "success") {
    throw "Latest build ($runId) finished with conclusion '$conclusion' instead of 'success'."
}

$downloadDir = Join-Path $env:TEMP "bluma-apk"
if (Test-Path $downloadDir) {
    Remove-Item -Path $downloadDir -Recurse -Force
}
New-Item -ItemType Directory -Path $downloadDir -Force | Out-Null

Write-Host "==> Downloading build artifacts to $downloadDir..." -ForegroundColor Cyan
& gh run download $runId --repo $Repo --dir $downloadDir
if ($LASTEXITCODE -ne 0) {
    throw "Failed to download artifacts for run $runId."
}

$apk = Get-ChildItem -Path $downloadDir -Recurse -Filter "*arm64-v8a*.apk" | Select-Object -First 1
if (-not $apk) {
    throw "No *arm64-v8a*.apk file found inside '$downloadDir'."
}

Write-Host "    Found APK: $($apk.FullName) ($([Math]::Round($apk.Length / 1MB, 2)) MB)" -ForegroundColor Gray

Write-Host "==> Checking connected Android devices via ADB..." -ForegroundColor Cyan
$adbOut = & adb devices 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "adb devices failed: $adbOut"
}

$deviceLines = $adbOut | Select-String -Pattern "^\S+\s+(device|unauthorized|offline)$"
$readyDevice = $deviceLines | Where-Object { $_.Line -match "\s+device$" } | Select-Object -First 1
if (-not $readyDevice) {
    $unauth = $deviceLines | Where-Object { $_.Line -match "\s+unauthorized$" } | Select-Object -First 1
    if ($unauth) {
        throw "Device detected but 'unauthorized'. Unlock your phone and accept the USB Debugging RSA fingerprint prompt."
    }
    throw "No authorized Android device in 'device' state found. Connect via USB and enable Developer Options > USB Debugging."
}

Write-Host "==> Installing APK (preserving app data)..." -ForegroundColor Cyan
& adb install -r $apk.FullName
if ($LASTEXITCODE -ne 0) {
    throw "adb install failed with exit code $LASTEXITCODE."
}

Write-Host "==> Launching Bluma ($PackageId)..." -ForegroundColor Cyan
& adb shell monkey -p $PackageId -c android.intent.category.LAUNCHER 1
if ($LASTEXITCODE -ne 0) {
    throw "Failed to launch '$PackageId' via adb."
}

Write-Host "==> Done! Bluma installed and launched cleanly." -ForegroundColor Green

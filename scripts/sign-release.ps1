param(
    [string]$Keystore = "$env:USERPROFILE\.android\debug.keystore",
    [string]$Alias = "androiddebugkey",
    [string]$StorePass = "android",
    [string]$KeyPass = "android"
)

$signer = "$env:ANDROID_HOME\build-tools\36.0.0\apksigner.bat"
if (-not (Test-Path $signer)) {
    $signer = "$env:USERPROFILE\AppData\Local\Android\Sdk\build-tools\36.0.0\apksigner.bat"
}

$flavors = @(
    @{ Dir = "foss"; Name = "phone-22-foss-release" },
    @{ Dir = "gplay"; Name = "phone-22-gplay-release" }
)

foreach ($flavor in $flavors) {
    $dir = "app\build\outputs\apk\$($flavor.Dir)\release"
    $unsigned = Join-Path $dir "$($flavor.Name)-unsigned.apk"
    $signed = Join-Path $dir "$($flavor.Name)-signed.apk"
    & $signer sign --ks $Keystore --ks-key-alias $Alias --ks-pass "pass:$StorePass" --key-pass "pass:$KeyPass" --out $signed $unsigned
    & $signer verify --verbose $signed
}

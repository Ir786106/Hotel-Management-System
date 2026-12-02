param([switch]$Installer, [string]$Version = '0.1.0', [string]$MavenOutput)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$target = if ($MavenOutput) { (Resolve-Path -LiteralPath $MavenOutput).ProviderPath } else { Join-Path $root 'target' }
$jar = Join-Path $target 'hotel-management-0.1.0-SNAPSHOT.jar'
$lib = Join-Path $target 'lib'
if (!(Test-Path -LiteralPath $jar) -or !(Test-Path -LiteralPath $lib -PathType Container)) {
    throw 'Build the managed distribution with Maven verify before packaging.'
}
if ($Installer -and (!(Get-Command candle.exe -ErrorAction SilentlyContinue) -or !(Get-Command light.exe -ErrorAction SilentlyContinue))) {
    throw 'The JDK 21 installer tool requires Windows WiX 3 (candle.exe and light.exe on PATH).'
}
$out = Join-Path $root ('build/managed-' + [guid]::NewGuid().ToString('N'))
$dist = Join-Path $out 'dist'
New-Item -ItemType Directory -Force $dist | Out-Null
Copy-Item -LiteralPath $jar -Destination $dist
Copy-Item -LiteralPath $lib -Destination $dist -Recurse
& jpackage --type app-image --dest $out --input $dist --icon (Join-Path $root "installer/hotel.ico") --name HotelManagementSystem --app-version $Version --main-jar (Split-Path $jar -Leaf)
if ($LASTEXITCODE -ne 0) { throw "Portable application image failed ($LASTEXITCODE)." }
$image = Join-Path $out 'HotelManagementSystem'
if ($Installer) {
    & jpackage --type msi --verbose --temp (Join-Path $out "installer-work") --dest $out --app-image $image --name HotelManagementSystem --app-version $Version --win-menu --win-shortcut --win-per-user-install
    if ($LASTEXITCODE -ne 0) { throw "MSI generator failed ($LASTEXITCODE)." }
}

@(
    Get-ChildItem -LiteralPath $dist -Recurse -File
    Get-ChildItem -LiteralPath $out -Filter '*.msi' -File
) | Sort-Object FullName | ForEach-Object {
    $path = [IO.Path]::GetRelativePath($out, $_.FullName).Replace('\','/')
    "$( (Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash.ToLowerInvariant() )  $path"
} | Set-Content -Encoding ascii (Join-Path $out 'SHA256SUMS.txt')
Write-Output "Managed distribution: $out"

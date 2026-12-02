param([switch]$Test, [switch]$MySqlTest, [switch]$AppImage, [switch]$Installer)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$out = Join-Path $root ('build/' + [Guid]::NewGuid().ToString('N'))
$classes = Join-Path $out 'classes'
$dist = Join-Path $out 'dist'
$lib = Join-Path $dist 'lib'
New-Item -ItemType Directory -Force $classes,$lib | Out-Null

$driver = 'mysql-connector-j-9.1.0.jar'
Copy-Item (Join-Path $root "mysql-connector-j-9.1.0/$driver") (Join-Path $lib $driver)
Copy-Item (Join-Path $root "mysql-connector-j-9.1.0/LICENSE") (Join-Path $lib "MYSQL-CONNECTOR-LICENSE.txt")
$classPath = "$lib/$driver"
$sourceRoot = Join-Path $root 'src'
$sources = (Get-ChildItem -LiteralPath $sourceRoot -Recurse -Filter '*.java').FullName | Sort-Object
& javac --release 21 -encoding UTF-8 -cp $classPath -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw "Compilation failed ($LASTEXITCODE)." }

$resources = Join-Path $classes 'icon'
New-Item -ItemType Directory -Force $resources | Out-Null
$names = @($sources | ForEach-Object {
    foreach ($match in [regex]::Matches([IO.File]::ReadAllText($_), '"icon/([^"]+)"')) {
        $match.Groups[1].Value
    }
}) | Sort-Object -Unique
foreach ($name in $names) {
    Copy-Item -LiteralPath (Join-Path $sourceRoot "icon/$name") -Destination $resources
}

$manifest = Join-Path $out 'MANIFEST.MF'
@"
Manifest-Version: 1.0
Main-Class: Hotel.Management.System.Splash
Class-Path: lib/$driver

"@ | Set-Content -Encoding ascii $manifest
$app = Join-Path $dist 'hotel-management.jar'
& jar --create --file $app --manifest $manifest --date '2026-01-01T00:00:00Z' -C $classes .
if ($LASTEXITCODE -ne 0) { throw "JAR creation failed ($LASTEXITCODE)." }
Write-Output "Application JAR: $app"

if ($Test -or $MySqlTest) {
    $testClasses = Join-Path $out 'test-classes'
    New-Item -ItemType Directory -Force $testClasses | Out-Null
    $tests = (Get-ChildItem (Join-Path $root 'tests') -Filter '*.java').FullName
    $testPath = ($testClasses, $app, $classPath) -join [IO.Path]::PathSeparator
    & javac --release 21 -encoding UTF-8 -cp $testPath -d $testClasses $tests
    if ($LASTEXITCODE -ne 0) { throw "Test compilation failed ($LASTEXITCODE)." }
    if ($MySqlTest) {
        & java -cp $testPath Hotel.Management.System.StayIntegration
        if ($LASTEXITCODE -ne 0) { throw "MySQL integration checks failed ($LASTEXITCODE)." }
    }
}

if ($Test) {
    $previousUrl = $env:HMS_DB_URL
    try {
        Remove-Item Env:HMS_DB_URL -ErrorAction SilentlyContinue
        & java -cp $testPath Hotel.Management.System.ModernizationSmoke $out
        if ($LASTEXITCODE -ne 0) { throw "Regression checks failed ($LASTEXITCODE)." }
    } finally {
        $env:HMS_DB_URL = $previousUrl
    }
}

if ($AppImage -or $Installer) {
    & jpackage --type app-image --dest $out --input $dist --icon (Join-Path $root "installer/hotel.ico") --name HotelManagementSystem --app-version 0.1.0 --main-jar hotel-management.jar --vendor "Hotel Management System"
    if ($LASTEXITCODE -ne 0) { throw "Application image creation failed ($LASTEXITCODE)." }
    Write-Output "Application image: $out/HotelManagementSystem"
}

if ($Installer) {
    if (!(Get-Command candle.exe -ErrorAction SilentlyContinue) -or !(Get-Command light.exe -ErrorAction SilentlyContinue)) {
        throw "Building an MSI with this JDK requires WiX 3, including candle.exe and light.exe on PATH."
    }
    & jpackage --type msi --verbose --temp (Join-Path $out "installer-work") --dest $out --app-image (Join-Path $out 'HotelManagementSystem') --name HotelManagementSystem --app-version 0.1.0 --win-menu --win-shortcut --win-per-user-install
    if ($LASTEXITCODE -ne 0) { throw "Windows installer creation failed ($LASTEXITCODE)." }
}

@(
    Get-ChildItem -LiteralPath $dist -Recurse -File
    Get-ChildItem -LiteralPath $out -Filter '*.msi' -File
) | Sort-Object FullName | ForEach-Object {
    $path = [IO.Path]::GetRelativePath($out, $_.FullName).Replace('\','/')
    "$( (Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash.ToLowerInvariant() )  $path"
} | Set-Content -Encoding ascii (Join-Path $out 'SHA256SUMS.txt')
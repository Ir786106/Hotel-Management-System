param([switch]$Test, [switch]$AppImage)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$out = Join-Path $root ('build/' + [Guid]::NewGuid().ToString('N'))
$classes = Join-Path $out 'classes'
$dist = Join-Path $out 'dist'
$lib = Join-Path $dist 'lib'
New-Item -ItemType Directory -Force $classes,$lib | Out-Null

$driver = 'mysql-connector-j-9.1.0.jar'
$adapter = 'rs2xml.jar'
Copy-Item (Join-Path $root "mysql-connector-j-9.1.0/$driver") (Join-Path $lib $driver)
Copy-Item (Join-Path $root $adapter) (Join-Path $lib $adapter)
$classPath = "$lib/$driver;$lib/$adapter"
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
Class-Path: lib/$driver lib/$adapter

"@ | Set-Content -Encoding ascii $manifest
$app = Join-Path $dist 'hotel-management.jar'
& jar --create --file $app --manifest $manifest --date '2026-01-01T00:00:00Z' -C $classes .
if ($LASTEXITCODE -ne 0) { throw "JAR creation failed ($LASTEXITCODE)." }
Write-Output "Application JAR: $app"

if ($Test) {
    $testClasses = Join-Path $out 'test-classes'
    New-Item -ItemType Directory -Force $testClasses | Out-Null
    $tests = (Get-ChildItem (Join-Path $root 'tests') -Filter '*.java').FullName
    & javac --release 21 -encoding UTF-8 -cp "$app;$classPath" -d $testClasses $tests
    if ($LASTEXITCODE -ne 0) { throw "Test compilation failed ($LASTEXITCODE)." }
    $previousUrl = $env:HMS_DB_URL
    try {
        Remove-Item Env:HMS_DB_URL -ErrorAction SilentlyContinue
        & java -cp "$testClasses;$app" Hotel.Management.System.ModernizationSmoke $out
        if ($LASTEXITCODE -ne 0) { throw "Regression checks failed ($LASTEXITCODE)." }
    } finally {
        $env:HMS_DB_URL = $previousUrl
    }
}

if ($AppImage) {
    & jpackage --type app-image --dest $out --input $dist --name HotelManagementSystem --app-version 0.1.0 --main-jar hotel-management.jar
    if ($LASTEXITCODE -ne 0) { throw "Application image creation failed ($LASTEXITCODE)." }
    Write-Output "Application image: $out/HotelManagementSystem"
}

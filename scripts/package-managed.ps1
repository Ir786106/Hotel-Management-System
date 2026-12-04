param([switch]$Installer, [string]$MavenOutput)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $IsWindows -or [System.Runtime.InteropServices.RuntimeInformation]::OSArchitecture -ne 'X64') {
    throw 'This package script targets Windows x64. Run it with PowerShell 7.'
}
$target = if ($MavenOutput) { (Resolve-Path -LiteralPath $MavenOutput).ProviderPath } else { Join-Path $root 'target' }

$pom = [xml](Get-Content -Raw -LiteralPath (Join-Path $root 'pom.xml'))
$version = [string]$pom.project.version
if ($version -notmatch '^(\d+\.\d+\.\d+)(?:-[0-9A-Za-z.-]+)?$') {
    throw "Unsupported package version: $version."
}
$windowsVersion = $Matches[1] # Windows Installer only accepts a numeric product version.
$jarName = "$($pom.project.artifactId)-$version.jar"
$jar = Join-Path $target $jarName
$lib = Join-Path $target 'lib'
if (!(Test-Path -LiteralPath $jar -PathType Leaf) -or !(Test-Path -LiteralPath $lib -PathType Container)) {
    throw 'Run Maven verify to produce the managed JAR and runtime dependencies before packaging.'
}
if ($Installer -and (!(Get-Command candle.exe -ErrorAction SilentlyContinue) -or !(Get-Command light.exe -ErrorAction SilentlyContinue))) {
    throw 'The Java 21 Windows installers require WiX 3 candle.exe and light.exe on PATH.'
}

$out = Join-Path $root ('build/managed-' + [guid]::NewGuid().ToString('N'))
$dist = Join-Path $out 'dist'
New-Item -ItemType Directory -Force $dist | Out-Null
Copy-Item -LiteralPath $jar -Destination $dist
Copy-Item -LiteralPath $lib -Destination $dist -Recurse
$docs = Join-Path $root 'docs/engineering'
$icon = Join-Path $root 'installer/hotel.ico'
$name = 'HotelManagementSystem'
$upgradeCode = '7ac8cd32-c492-3a6a-b0ca-8304f4257132'
$prefix = "$name-$version"
$artifacts = [System.Collections.Generic.List[string]]::new()

& jpackage --type app-image --dest $out --input $dist --icon $icon --name $name --app-version $windowsVersion --main-jar $jarName
if ($LASTEXITCODE -ne 0) { throw "Application image failed ($LASTEXITCODE)." }
$image = Join-Path $out $name

if ($Installer) {
    foreach ($type in 'msi', 'exe') {
        $work = Join-Path $out ("installer-work-" + $type)
        & jpackage --type $type --verbose --temp $work --dest $out --app-image $image --name $name --app-version $windowsVersion `
            --win-menu --win-menu-group 'Hotel Management System' --win-shortcut --win-shortcut-prompt `
            --win-dir-chooser --win-per-user-install --win-upgrade-uuid $upgradeCode
        if ($LASTEXITCODE -ne 0) { throw "$type installer generation failed ($LASTEXITCODE)." }
        $generatedFile = Join-Path $out "$name-$windowsVersion.$type"
        $artifact = if ($type -eq 'msi') { "$prefix-windows-x64.msi" } else { "$name-Setup-$version-windows-x64.exe" }
        Rename-Item -LiteralPath $generatedFile -NewName $artifact
        $artifacts.Add((Join-Path $out $artifact))
    }
}

foreach ($path in $dist, $image) {
    Copy-Item -LiteralPath (Join-Path $docs 'INSTALLATION_GUIDE.md'), (Join-Path $docs 'DATABASE.md'), (Join-Path $docs 'DEPENDENCIES.md') -Destination $path
}
$portable = Join-Path $out "$prefix-windows-x64-portable.zip"
$javaZip = Join-Path $out "$prefix-jar.zip"
& tar.exe -a -cf $portable -C $out $name
if ($LASTEXITCODE -ne 0) { throw "Portable ZIP generation failed ($LASTEXITCODE)." }
& tar.exe -a -cf $javaZip -C $dist .
if ($LASTEXITCODE -ne 0) { throw "JAR ZIP generation failed ($LASTEXITCODE)." }
$artifacts.Add($portable)
$artifacts.Add($javaZip)

$artifacts | Sort-Object | ForEach-Object {
    "$((Get-FileHash -Algorithm SHA256 -LiteralPath $_).Hash.ToLowerInvariant())  $(Split-Path -Leaf $_)"
} | Set-Content -Encoding ascii (Join-Path $out 'SHA256SUMS.txt')
Write-Output "Managed distribution: $out"

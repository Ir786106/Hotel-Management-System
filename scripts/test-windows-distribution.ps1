param([Parameter(Mandatory)][string]$Distribution)
$ErrorActionPreference = 'Stop'
$package = (Resolve-Path -LiteralPath $Distribution).ProviderPath
$checksums = Join-Path $package 'SHA256SUMS.txt'
$verified = @{}
foreach ($line in Get-Content -LiteralPath $checksums) {
    if ($line -notmatch '^([a-f0-9]{64})  ([a-zA-Z0-9._-]+)$') {
        throw "Invalid checksum line in $checksums."
    }
    $expected = $Matches[1]
    $name = $Matches[2]
    $file = Join-Path $package $name
    if ((Get-FileHash -Algorithm SHA256 -LiteralPath $file).Hash -ne $expected) {
        throw "SHA-256 verification failed for $name."
    }
    $verified[$name] = $file
}

$extract = Join-Path $package ('verification-' + [guid]::NewGuid().ToString('N'))
$portable = Join-Path $extract 'portable'
$java = Join-Path $extract 'jar'
New-Item -ItemType Directory $portable, $java | Out-Null
$portableZip = @($verified.Values | Where-Object { $_ -like '*-portable.zip' })
$jarZip = @($verified.Values | Where-Object { $_ -like '*-jar.zip' })
if ($portableZip.Count -ne 1 -or $jarZip.Count -ne 1) { throw 'Both ZIP distributions are required.' }

Expand-Archive -LiteralPath $portableZip[0] -DestinationPath $portable
$launcher = Join-Path $portable 'HotelManagementSystem/HotelManagementSystem.exe'
$runtime = Join-Path $portable 'HotelManagementSystem/runtime/lib/modules'
if (!(Test-Path -LiteralPath $runtime -PathType Leaf)) { throw 'Bundled Java runtime is missing.' }
$process = Start-Process -FilePath $launcher -ArgumentList '--startup-check' -PassThru -WindowStyle Hidden
if (!$process.WaitForExit(30000)) {
    Stop-Process -Id $process.Id
    throw 'Portable application startup timed out.'
}
if ($process.ExitCode -ne 0) { throw "Portable application startup failed ($($process.ExitCode))." }

Expand-Archive -LiteralPath $jarZip[0] -DestinationPath $java
$jars = @(Get-ChildItem -LiteralPath $java -Filter '*.jar' -File)
if ($jars.Count -ne 1) { throw 'The Java distribution must contain exactly one launcher JAR at its root.' }
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::OpenRead($jars[0].FullName)
try {
    foreach ($size in 16,24,32,48,64,128,256) {
        if (!$archive.GetEntry("icon/brand-$size.png")) { throw "The launcher JAR is missing the official $size-pixel icon." }
    }
} finally { $archive.Dispose() }
& java -jar $jars[0].FullName --startup-check
if ($LASTEXITCODE -ne 0) { throw "Extracted JAR startup failed ($LASTEXITCODE)." }
'PASS distribution hashes, portable runtime, official icon resources and ZIP startup checks.'

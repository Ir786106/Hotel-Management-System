param([switch]$Setup)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$pom = [xml](Get-Content -Raw -LiteralPath (Join-Path $root 'pom.xml'))
$jar = Join-Path $root "target/$($pom.project.artifactId)-$($pom.project.version).jar"
if (!(Test-Path -LiteralPath $jar -PathType Leaf)) {
    throw 'Build the Maven project with verify before starting the application.'
}
$java = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin/java.exe'))) {
    Join-Path $env:JAVA_HOME 'bin/java.exe'
} else {
    (Get-Command java.exe -ErrorAction SilentlyContinue).Source
}
if (!$java) {
    $java = Get-ChildItem (Join-Path $env:ProgramFiles 'Java') -Filter 'jdk-21*' -Directory |
        Sort-Object Name -Descending | Select-Object -First 1 -ExpandProperty FullName
    if (!$java) { throw 'Install Java 21 or set JAVA_HOME to its installation directory.' }
    $java = Join-Path $java 'bin/java.exe'
}
if ($Setup) {
    & $java -cp "$jar;$(Join-Path $root 'target/lib/*')" Hotel.Management.System.LocalSetup $root
    exit $LASTEXITCODE
}
$service = Get-Service -Name MySQL84 -ErrorAction SilentlyContinue
if (!$service) { throw 'The MySQL84 service is missing. Configure the separate MySQL 8.4 instance first.' }
if ($service.Status -ne 'Running') {
    Start-Service -InputObject $service
    $service.WaitForStatus('Running', [TimeSpan]::FromSeconds(20))
}
$secret = Read-Host 'Password for the MySQL hms_app account' -AsSecureString
$pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
try {
    $env:HMS_DB_URL = 'jdbc:mysql://127.0.0.1:3307/hotelMS?sslMode=REQUIRED'
    $env:HMS_DB_USER = 'hms_app'
    $env:HMS_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    if (!$env:HMS_DB_PASSWORD) { throw 'The database password is required.' }
    & $java -cp "$jar;$(Join-Path $root 'target/lib/*')" Hotel.Management.System.LocalSetup --check
    if ($LASTEXITCODE -ne 0) { throw 'The JDBC connection or schema check failed. Confirm the runtime account and use the setup wizard if needed.' }
    Start-Process -FilePath $java -ArgumentList @('-jar', ('"{0}"' -f $jar)) -WorkingDirectory $root
} finally {
    Remove-Item Env:HMS_DB_PASSWORD -ErrorAction SilentlyContinue
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
    $secret.Dispose()
}

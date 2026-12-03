param(
    [Parameter(Mandatory)][string]$MySqlHome,
    [string]$MavenCommand = 'mvn.cmd',
    [string]$MavenRepository
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
$fixture = Join-Path $root ('build/mysql-fixture-' + [guid]::NewGuid().ToString('N'))
$process = $null
$variables = 'MYSQL_PWD','HMS_DB_PASSWORD','HMS_DB_USER','HMS_DB_URL'
$previous = @{}
foreach ($name in $variables) { $previous[$name] = [Environment]::GetEnvironmentVariable($name) }
$init = Join-Path $fixture 'init.sql'
try {
    $base = (Resolve-Path -LiteralPath $MySqlHome).Path
    $mysqld = Join-Path $base 'bin/mysqld.exe'
    $mysql = Join-Path $base 'bin/mysql.exe'
    $dump = Join-Path $base 'bin/mysqldump.exe'
    New-Item -ItemType Directory -Force $fixture | Out-Null
    $datadir = Join-Path $fixture 'data'
    & $mysqld --no-defaults --initialize-insecure "--basedir=$base" "--datadir=$datadir" "--log-error=$fixture/initialize.log"
    if ($LASTEXITCODE -ne 0) { throw 'Disposable MySQL initialization failed.' }

    $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    $probe.Start()
    $port = $probe.LocalEndpoint.Port
    $probe.Stop()
    $password = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(32)) + '!1a'
    "ALTER USER 'root'@'localhost' IDENTIFIED BY '$password';" | Set-Content -Encoding ascii $init
    $arguments = @('--no-defaults', "--basedir=`"$base`"", "--datadir=`"$datadir`"",
        '--bind-address=127.0.0.1', "--port=$port", '--mysqlx=OFF', '--skip-log-bin',
        "--init-file=`"$init`"", "--log-error=`"$fixture/server.log`"")
    $process = Start-Process -FilePath $mysqld -ArgumentList $arguments -WindowStyle Hidden -PassThru
    $env:MYSQL_PWD = $password
    $options = @('--no-defaults','--protocol=tcp','--host=127.0.0.1',"--port=$port",'--user=root')
    $client = $options + @('--batch','--skip-column-names')
    $ready = $false
    foreach ($attempt in 1..35) {
        $version = & $mysql @client -e 'SELECT VERSION()' 2>$null
        if ($LASTEXITCODE -eq 0) { $ready = $true; break }
        if ($process.HasExited) { break }
        Start-Sleep -Seconds 1
    }
    if (!$ready) { throw "Disposable MySQL did not start. See $fixture/server.log." }
    Remove-Item -LiteralPath $init
    Write-Output "MySQL $version available in disposable fixture"

    (Get-Content -Raw -LiteralPath 'My SQL.sql').Replace('hotelMS', 'hms_test') | & $mysql @client
    if ($LASTEXITCODE) { throw 'Fresh development schema failed.' }
    foreach ($attempt in 1..2) {
        Get-Content -Raw 'database/migrations/V001__account_hashes.sql' | & $mysql @client hms_test
        if ($LASTEXITCODE) { throw 'Account migration failed.' }
    }

    Get-Content -Raw 'database/migrations/V002__dated_reservations.sql' | & $mysql @client hms_test
    if ($LASTEXITCODE) { throw 'Reservation migration failed.' }

    foreach ($attempt in 1..2) {
        Get-Content -Raw 'database/migrations/V003__stay_folios.sql' | & $mysql @client hms_test
        if ($LASTEXITCODE) { throw 'Folio migration failed.' }
    }

    Get-Content -Raw 'database/migrations/V004__guest_identities.sql' | & $mysql @client hms_test
    if ($LASTEXITCODE) { throw 'Guest identity migration failed.' }
    Get-Content -Raw 'database/migrations/V005__folio_credit_refunds.sql' | & $mysql @client hms_test
    if ($LASTEXITCODE) { throw 'Refund migration failed.' }
    $env:HMS_DB_URL = "jdbc:mysql://127.0.0.1:$port/hms_test"
    $env:HMS_DB_USER = 'root'
    $env:HMS_DB_PASSWORD = $password
    $mavenOptions = @('-B','-ntp','verify')
    if ($MavenRepository) { $mavenOptions += "-Dmaven.repo.local=$MavenRepository" }
    & $MavenCommand @mavenOptions
    if ($LASTEXITCODE) { throw 'Maven verification failed.' }
    $testClasspath = 'target/test-classes;target/classes;target/lib/*'
    & java -cp $testClasspath Hotel.Management.System.StayIntegration
    if ($LASTEXITCODE) { throw 'MySQL integration failed.' }

    Get-Content -Raw 'database/fixtures/legacy-customer.sql' | & $mysql @client
    if ($LASTEXITCODE) { throw 'Legacy customer fixture creation failed.' }
    $env:HMS_DB_URL = "jdbc:mysql://127.0.0.1:$port/hms_legacy_test"
    foreach ($mode in '--preview','--apply','--apply') {
        & java -cp $testClasspath Hotel.Management.System.LegacyCustomerMigration $mode
        if ($LASTEXITCODE) { throw "Legacy customer migration $mode failed." }
    }
    $copied = & $mysql @client hms_legacy_test -e "SELECT COUNT(*) FROM customer WHERE document <=> docunent AND deposit <=> deposite"
    if ($LASTEXITCODE -or $copied -ne '2') { throw 'Legacy data mismatch.' }
    Write-Output 'PASS additive legacy customer column migration and repeat run'

    $backup = Join-Path $fixture 'fixture.sql'
    & $dump @options --single-transaction "--result-file=$backup" hms_test
    if ($LASTEXITCODE) { throw 'Synthetic backup failed.' }
    & $mysql @client -e 'CREATE DATABASE hms_restore'
    if ($LASTEXITCODE) { throw 'Synthetic restore setup failed.' }
    Get-Content -Raw -LiteralPath $backup | & $mysql @client hms_restore
    if ($LASTEXITCODE) { throw 'Synthetic restore failed.' }
    $counts = 'SELECT (SELECT COUNT(*) FROM room), (SELECT COUNT(*) FROM customer), (SELECT COUNT(*) FROM app_account), (SELECT SUM(deposit) FROM customer), (SELECT COUNT(*) FROM room_reservation), (SELECT COUNT(*) FROM guest_stay), (SELECT SUM(amount) FROM folio_receipt), (SELECT SUM(total) FROM stay_invoice), (SELECT SUM(amount) FROM folio_refund)'
    $expected = & $mysql @client hms_test -e $counts
    $actual = & $mysql @client hms_restore -e $counts
    if ($LASTEXITCODE -or !$expected -or $expected -ne $actual) { throw 'Restored totals differ.' }
    Write-Output 'PASS restored synthetic room/stay/account/reservation counts and deposit total, guest links, receipts, refunds and invoices'
    Remove-Item -LiteralPath $backup
} finally {
    if (Test-Path -LiteralPath $init) { Remove-Item -LiteralPath $init }
    if ($process -and !$process.HasExited) {
        & $mysql @client -e 'SHUTDOWN' 2>$null
        if (!$process.WaitForExit(10000)) { Stop-Process -Id $process.Id }
    }
    foreach ($name in $variables) {
        [Environment]::SetEnvironmentVariable($name, $previous[$name])
    }
    Pop-Location
}

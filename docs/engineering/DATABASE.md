# Isolated database setup

This setup targets an empty synthetic MySQL 8.4 instance. The bootstrap script creates hotelMS in the instance selected by the operator. Use a different local port, such as 3307, to keep the test instance separate from operational software. Supply the actual configured port and account names.

```powershell
mysql --protocol=tcp --port=3307 --user=YOUR_SCHEMA_ADMIN --password --execute="source My SQL.sql"
mysql --protocol=tcp --port=3307 --user=YOUR_SCHEMA_ADMIN --password --database=hotelMS --execute="source database/migrations/V001__account_hashes.sql"
mysql --protocol=tcp --port=3307 --user=YOUR_SCHEMA_ADMIN --password --database=hotelMS --execute="source database/migrations/V002__dated_reservations.sql"
mysql --protocol=tcp --port=3307 --user=YOUR_SCHEMA_ADMIN --password --database=hotelMS --execute="source database/migrations/V003__stay_folios.sql"
mysql --protocol=tcp --port=3307 --user=YOUR_SCHEMA_ADMIN --password --database=hotelMS --execute="source database/migrations/V004__guest_identities.sql"
mysql --protocol=tcp --port=3307 --user=YOUR_SCHEMA_ADMIN --password --database=hotelMS --execute="source database/migrations/V005__folio_credit_refunds.sql"
```

Use a schema administrator for DDL and an authorized enrollment account for bootstrapping accounts. Configure the process environment through a protected launcher or terminal. For a temporary PowerShell session with PowerShell 7.2 or later:

```powershell
$env:HMS_DB_URL = 'jdbc:mysql://127.0.0.1:3307/hotelMS'
$env:HMS_DB_USER = Read-Host 'Database user'
$env:HMS_DB_PASSWORD = Read-Host 'Database password' -MaskInput
java -cp '.\target\hotel-management-0.1.0-SNAPSHOT.jar;.\target\lib\*' Hotel.Management.System.Accounts hotel-admin ADMIN
java -cp '.\target\hotel-management-0.1.0-SNAPSHOT.jar;.\target\lib\*' Hotel.Management.System.Accounts front-desk RECEPTION
Remove-Item Env:HMS_DB_PASSWORD
```

Enter passphrases only in the enrollment prompt. Reconfigure the process environment with the authorized runtime database account before running the JAR or Windows launcher. The application does not use the old plaintext login tables.

## Migration and recovery status

V001 creates the account table. V002 adds dated reservations. Apply V003 and V004 afterward for new-stay folios and guest links. Both scripts target the canonical expected schema. The fresh bootstrap uses canonical customer columns, driver keys and unique departments. CREATE TABLE IF NOT EXISTS does not repair old table definitions. A legacy cutover still requires mapping both customer spelling variants, validating driver plates and fares, reconciling duplicate departments, preserving original guest identifiers, and documenting legacy balances. The disposable legacy customer CLI copied historical aliases without removing them. A synthetic MySQL 8.4 dump and restore matched the compared row counts and deposit sum. Full legacy-data import and operational recovery remain open.

Before any future operational upgrade, obtain a transaction-consistent logical dump with the operator's backup account and approved storage. Restore it under a new schema on an isolated server, record version and row counts, and reconcile occupancy, active stays and deposit totals before applying migrations. Retain the untouched source and reference backup throughout the trial. Validate a rollback by reconnecting the old application to the preserved old schema without replaying operations blindly.

Use the disposable fixture script to replay the migration and recovery checks with a verified Windows MySQL archive:

    ./scripts/test-mysql-portable.ps1 -MySqlHome <portable-MySQL-directory>

The script provisions a loopback instance under the ignored build directory and shuts it down afterward. It never attaches to an existing MySQL server. See the QA report for the verified scope.

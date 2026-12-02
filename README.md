<div align="center">Hotel Management System
<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=21&pause=1200&color=2563EB&center=true&vCenter=true&width=680&lines=Java+Desktop+Hotel+Management;Front+Desk+%7C+Rooms+%7C+Guest+Records;MySQL+%7C+JDBC+%7C+Java+Swing" alt="Hotel Management System animated heading" />A Java desktop application for hotel front-desk operations and administration.









Overview · Features · Architecture · Installation · Testing · Roadmap
</div>Overview
Hotel Management System is a Java Swing desktop application designed to centralize hotel reception and administrative workflows. It provides interfaces for customer registration, room allocation, stay updates, checkout, employee records, transport information, and basic financial reporting, backed by a MySQL database.

The project is being modernized with password hashing, environment-based database configuration, transactional stay operations, exact monetary arithmetic, and reproducible Java 21-targeted builds.
Development status: This repository contains an evolving PMS prototype. Live database workflows, comprehensive authorization, concurrency, financial accuracy, and production deployment require further validation. Do not use it with real guest data until those checks are complete.

Features
Area	Current source capabilities
Authentication	Reception and administrator login; enabled-account and role checks
Administration	Employee, room, driver and department budget management screens
Front desk	Customer registration, customer information and stay updates
Room management	Room records, room search, availability and cleaning status
Check-in	Transactional assignment of an available, clean room
Room transfer	Transactional room changes and release of the previous room
Checkout	Balance recheck, stay closure and room release with dirty status
Finance	Deposit and pending balance calculations, income and budget screens
Staff	Employee, manager and department information
Transport	Driver records and pickup-service information


These features are represented in the source code; their full end-to-end behavior has not been certified for production.
User roles
Role	Intended responsibilities
ADMIN	Room, employee, driver and budget administration
RECEPTION	Customer registration, room search, stay updates, checkout and reception operations


Accounts are created through an interactive enrollment command. No default application password is required or published in this README.
Architecture
```mermaid
flowchart TD
    A[Windows desktop user] --> B[Java Swing UI]
    B --> C[Accounts and Session]
    B --> D[StayOperations and RoomSearch]
    B --> E[Other management screens]
    C --> F[Database connection layer]
    D --> F
    E --> G[Legacy connection adapter]
    G --> F
    F --> H[(MySQL / InnoDB)]
```
The current codebase combines Swing screens with shared authentication, database, and stay-operation classes. A complete layered service/repository architecture is a future modernization goal.
Technology stack
Component	Technology
Language	Java (21 build target)
Interface	Swing / AWT
Database	MySQL, InnoDB
Database connectivity	JDBC, MySQL Connector/J 9.1.0
Table integration	rs2xml
Password hashing	PBKDF2-HMAC-SHA256, 600,000 iterations
Money handling	BigDecimal and DECIMAL(10,2) in selected workflows
Build	PowerShell, javac, jar
Packaging	jpackage application image
Testing	Custom Java smoke-test runner
Version control	Git and Git LFS


Project structure
Hotel-Management-System/
├── database/
│   └── migrations/V001__account_hashes.sql
├── mysql-connector-j-9.1.0/
│   ├── LICENSE
│   └── mysql-connector-j-9.1.0.jar
├── scripts/
│   └── build.ps1
├── src/
│   ├── Hotel/Management/System/
│   │   ├── Accounts.java
│   │   ├── Session.java
│   │   ├── Database.java
│   │   ├── StayOperations.java
│   │   ├── Login.java
│   │   ├── Dashboard.java
│   │   ├── Admin.java
│   │   ├── Reception.java
│   │   └── ...
│   ├── META-INF/MANIFEST.MF
│   └── icon/
├── tests/ModernizationSmoke.java
├── My SQL.sql
├── launch4j-config.xml
├── rs2xml.jar
├── .gitattributes
├── .gitignore
└── README.md
Installation
1. Prerequisites
- Windows and PowerShell for the supplied build script
- JDK 21 with java, javac, jar and optionally jpackage on PATH
- MySQL Server and MySQL command-line client or Workbench
- Git and Git LFS
- A graphical desktop session for Swing UI checks
java -version
javac -version
git --version
git lfs version
mysql --version
2. Clone the repository
git lfs install
git clone https://github.com/Ir786106/Hotel-Management-System.git
cd Hotel-Management-System
git lfs pull
The project uses Git LFS for Dashboard.gif, Room2.gif and Room3.gif. A normal source archive may not include the original LFS objects. Prefer cloning with Git LFS enabled.
3. Initialize a development database
Use a new, isolated MySQL database environment. Review the SQL before applying it to any existing database and back up existing data first.

Open the MySQL client:
mysql -u root -p
Run the following inside the MySQL client from the repository root:
SOURCE My SQL.sql;
USE hotelMS;
SOURCE database/migrations/V001__account_hashes.sql;
SHOW TABLES;
The base schema creates room, customer, employee, driver and department. The account migration adds app_account.

Create a dedicated local application database user, replacing the placeholder with a strong password:
CREATE USER 'hms_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';
GRANT SELECT, INSERT, UPDATE ON hotelMS.* TO 'hms_app'@'localhost';
EXIT;
Use an authorized administrative database account for schema changes, not the application's runtime account. Adjust runtime grants only if a verified feature requires them.
4. Configure the database connection
Set these variables in the PowerShell session used to run Java. Avoid putting real credentials into Git-tracked files.
$env:HMS_DB_URL = 'jdbc:mysql://localhost:3306/hotelMS'
$env:HMS_DB_USER = 'hms_app'
$credential = Get-Credential -UserName 'hms_app' -Message 'Enter the local MySQL password'
$env:HMS_DB_PASSWORD = $credential.GetNetworkCredential().Password
The password is held in the current process environment, not encrypted storage. Use only an isolated development environment, and remove it when finished with Remove-Item Env:HMS_DB_PASSWORD.
5. Build the application
From the repository root:
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build.ps1
Review the script before executing it. It compiles with javac --release 21, copies referenced resources and packages the application with its JDBC and rs2xml libraries.

Output structure:
build/<generated-id>/dist/
├── hotel-management.jar
└── lib/
    ├── mysql-connector-j-9.1.0.jar
    └── rs2xml.jar
Find the most recently built JAR:
$jar = Get-ChildItem .\build -Recurse -Filter hotel-management.jar -File |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
Keep the lib folder beside the JAR.
6. Create application accounts
With the database environment variables configured and a successful build, run these in an interactive PowerShell terminal:
java -cp $jar.FullName Hotel.Management.System.Accounts hotel_admin ADMIN
java -cp $jar.FullName Hotel.Management.System.Accounts frontdesk RECEPTION
Each command prompts for a matching passphrase of 15–128 characters. Choose distinct strong passphrases. Enrollment inserts new accounts; it does not reset existing accounts.
7. Launch the application
java -jar $jar.FullName
The executable entry point is Hotel.Management.System.Splash, which opens the login screen.
Testing
Run the included smoke-test suite:
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build.ps1 -Test
The suite checks exact-money validation, password derivation, login startup, room-search behavior without database configuration, and disabled checkout when no balance is loaded. Swing checks are skipped in headless environments. The test runner temporarily removes HMS_DB_URL to exercise offline behavior.

This suite is not a substitute for live MySQL integration tests, financial reconciliation, authorization tests, or concurrency testing.
Windows application packaging
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build.ps1 -AppImage
This invokes jpackage --type app-image to create an application image under the generated build directory. It is not an MSI or setup EXE installer. No published binary release is currently documented; see GitHub Releases for future releases.
Security and data integrity
- Password hashes use PBKDF2-HMAC-SHA256 with random 16-byte salts and 256-bit derived hashes.
- Database credentials are supplied through environment variables.
- Authentication and selected stay operations use parameterized SQL statements.
- Stay writes use transactions with commit and rollback handling.
- Room allocation checks both availability and cleanliness.
- Checkout rechecks the balance and rejects a positive outstanding amount.
- Monetary input is validated using BigDecimal in selected workflows.
The application still needs a comprehensive security review, service-level permission coverage and live database verification. The current balance calculation uses the room's current price minus the deposit; it is not a complete invoice or payment ledger. Never publish real guest records, passwords or database dumps.
Application preview
<div align="center">
<img src="src/icon/Reception.png" alt="Existing reception artwork asset" width="150" />
<img src="src/icon/room.png" alt="Existing room artwork asset" width="100" />
<img src="src/icon/customer.png" alt="Existing customer artwork asset" width="100" />
</div>Existing application artwork, not screenshots of running screens. Publish only assets for which redistribution rights are confirmed. Actual application screenshots and an optimized demo recording are planned.
Troubleshooting
Problem	Suggested action
java or javac not recognized	Install JDK 21 and configure PATH.
MySQL connection is not configured	Set all three HMS_DB_* environment variables in the launch terminal.
Access denied or connection refused	Verify MySQL is running, credentials, host, and grants.
app_account table missing	Apply the account migration to hotelMS.
Login fails	Enroll an enabled account with the correct role and passphrase.
Images missing or invalid	Run git lfs pull and rebuild.
JDBC class missing	Keep the generated lib directory beside the application JAR.
UI tests skipped	Run the suite in a graphical desktop session.


Roadmap
- [x] Java Swing desktop application source
- [x] MySQL schema and account migration
- [x] Password hashing and environment-based database settings
- [x] Transactional stay-operation implementation
- [x] Java 21-targeted PowerShell build script and smoke-test source
- [ ] Complete live MySQL integration and concurrency testing
- [ ] Modern responsive desktop UI and optimized artwork
- [ ] Date-based reservations and independent guest/stay identifiers
- [ ] Rate snapshots, itemized invoices and payment/refund ledger
- [ ] Housekeeping, maintenance and inventory modules
- [ ] Expanded authorization, audit logging and backup recovery
- [ ] Maven dependency management and GitHub Actions CI
- [ ] Verified Windows installer and versioned releases
Checked items indicate source availability, not a certification of runtime behavior.
Contributing
Open an issue to report a reproducible bug or propose an improvement. Include environment details, expected and actual behavior, and relevant test results. Redact all secrets and personal data.

For contributions, use a separate branch, keep changes focused, run the build and smoke tests, and submit a pull request if invited by the maintainer.
License and third-party components
No project-level license is currently present in the reviewed repository. Public visibility does not grant permission to redistribute or modify the project. Obtain permission from the rights holder before reuse.

MySQL Connector/J includes its own license file. The licensing and redistribution terms for rs2xml and bundled artwork should be verified independently.
Maintainer
Ir786106 — GitHub repository owner and maintainer.

Repository · Issues · Releases
<div align="center">Hotel Management System — Java desktop software for hotel operations.

If this project is useful to you, consider starring the repository.

Back to top
</div>

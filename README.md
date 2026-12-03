# Hotel Management System

![Animated project heading](https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=20&pause=1200&color=2563EB&width=680&lines=Hotel+Management+System;Java+Swing+%C2%B7+MySQL+%C2%B7+JDBC)

![Java 21](https://img.shields.io/badge/Java-21-2563EB) ![Swing desktop](https://img.shields.io/badge/UI-Swing-0F172A) ![MySQL 8.4 fixture](https://img.shields.io/badge/Database-MySQL_8.4-2563EB)

Java Swing desktop software for a single hotel. This development build supports account sign-in, front-desk room monitoring, room search and housekeeping, dated reservations, walk-in and reserved check-in, room transfers, checkout, staff and transport directories, and department budgets. See the [current scope and release gates](docs/engineering/RELEASE_STATUS.md) before connecting it to hotel data.

![Front desk dashboard showing the offline state](docs/screenshots/Dashboard-offline.png)

## Roles and configuration

| Role | Current scope |
|---|---|
| Reception | Dashboard, reservations, check-in, transfers, checkout and housekeeping |
| Administration | Room, employee, driver and budget administration |

Supply HMS_DB_URL, HMS_DB_USER and HMS_DB_PASSWORD through the launch environment. The database guide covers isolated provisioning and interactive account enrollment.

## Build and run

Prerequisites are Java 21, Maven for the managed build, and Git LFS for a complete copy of historical artwork. A Windows PowerShell build is available for local development using the tracked JDBC driver.

```powershell
git lfs install
git lfs pull
mvn --batch-mode verify
java -jar .\target\hotel-management-0.1.0-SNAPSHOT.jar
```

Alternatively, build the runnable JAR and bundled Windows application image with the following command. The script prints the artifact location and writes SHA-256 checksums for the distribution files.

```powershell
.\scripts\build.ps1 -Test -AppImage
```

The sign-in screen can launch without MySQL. For an isolated MySQL 8.4 development instance, see [Database setup](docs/engineering/DATABASE.md) for schema initialization and account enrollment, and [Application operation](docs/engineering/OPERATIONS.md) for the available workflows.

## Test and package

- `mvn verify` runs the offline smoke suite. UI cases are skipped in headless sessions.
- `bash scripts/test-fixture.sh` provisions a disposable MySQL container, compiles the project, and tests database-backed room operations. Requires Docker, Maven, Bash and OpenSSL.
- `./scripts/package-managed.ps1` packages the Maven build with its runtime, and `-Installer` additionally requests an MSI with WiX 3. Check the [release status](docs/engineering/RELEASE_STATUS.md) for verification limits.

See the [Windows distribution guide](docs/engineering/DEPLOYMENT.md), [dependency inventory](docs/engineering/DEPENDENCIES.md) and [screen captures](docs/engineering/SCREENSHOTS.md). The [architecture](docs/engineering/ARCHITECTURE.md) describes the current packages, data model, and role boundaries. The [report catalog](docs/engineering/REPORT_CATALOG.md) tracks available reports and required data. The [security policy](SECURITY.md) explains configuration and sensitive data handling.

The MySQL JAR is governed by Oracle's supplied license. The repository does not currently establish redistribution rights for all project artwork or a first-party software license. Public distribution requires confirming both.

## Troubleshooting

| Symptom | Check |
|---|---|
| Sign-in is unavailable | Verify the target instance, HMS_DB environment values and account migration |
| Rooms or reservations are unavailable | Apply all documented migrations to the isolated schema and verify the runtime account grants |
| JDBC class missing | Keep the generated lib directory beside the JAR |
| UI checks skipped | Run tests in a graphical desktop session |

Maintainer: [Ir786106](https://github.com/Ir786106). Report reproducible bugs without guest data or credentials.

## Project layout

| Path | Contents |
|---|---|
| src/Hotel/Management/System | Swing views, account logic, stay operations and JDBC queries |
| database/migrations | MySQL account and reservation schema changes |
| scripts | Builds, packaging and disposable MySQL fixtures |
| tests | Runnable offline and MySQL test suites |
| docs/engineering | Setup, operator workflows, issue, module and report registers |
| docs/screenshots | Actual screenshots captured without a live hotel database |

## Roadmap

New stays use a recorded folio and settled invoice. Historical stays without a verified folio require reconciliation. Full accounting controls, complete legacy migration, and wider permission and reporting coverage remain development work. See the [Phase 2 financial rules](docs/engineering/FOLIOS_AND_GUESTS.md). See the release status for the full gates.

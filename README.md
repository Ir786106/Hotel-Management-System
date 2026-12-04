# Hotel Management System

<p align="center"><img src="src/icon/brand-256.png" alt="Official Hotel Management System logo" width="112" height="112"></p>

![Hotel Management System animated banner](docs/assets/readme-hero.svg)

A Java Swing front desk for a single hotel. Manage room availability, dated reservations, guest stays, and settlement in MySQL.

[![Java 21](https://img.shields.io/badge/Java-21-2563EB?style=flat-square)](https://openjdk.org/projects/jdk/21/) [![Swing](https://img.shields.io/badge/UI-Swing-0F172A?style=flat-square)](#technology) [![MySQL](https://img.shields.io/badge/MySQL-8.4-2563EB?style=flat-square)](docs/engineering/DATABASE.md) [![JDBC](https://img.shields.io/badge/Data-JDBC-0F172A?style=flat-square)](docs/engineering/DEPENDENCIES.md) [![Maven](https://img.shields.io/badge/Build-Maven-2563EB?style=flat-square)](#developer-setup) [![Windows x64](https://img.shields.io/badge/Package-Windows_x64-0F172A?style=flat-square)](#download-and-installation)

[![Windows build](https://github.com/Ir786106/Hotel-Management-System/actions/workflows/windows-build.yml/badge.svg?branch=main)](https://github.com/Ir786106/Hotel-Management-System/actions/workflows/windows-build.yml) [![GitHub stars](https://img.shields.io/github/stars/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/stargazers) [![GitHub forks](https://img.shields.io/github/forks/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/forks) [![GitHub issues](https://img.shields.io/github/issues/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/issues) [![Last commit](https://img.shields.io/github/last-commit/Ir786106/Hotel-Management-System/main?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/commits/main/)

[Application preview](#application-preview) · [Download and installation](#download-and-installation) · [Developer setup](#developer-setup) · [Release status](docs/engineering/RELEASE_STATUS.md)

## Application preview

![Tour of the sign-in, dashboard and checkout windows in the offline smoke test](docs/assets/offline-tour.gif)

The tour uses actual Swing captures from the offline smoke test. See [light and dark previews and before-and-after captures](docs/engineering/SCREENSHOTS.md).

The front desk and administration share a workspace with role-specific navigation, a collapsible sidebar, and live theme switching. Reservations support date and status filters. Rooms have table and grid views. [UI modernization and verification](docs/engineering/UI_UX_MODERNIZATION_REPORT.md)

| Area | Current capability |
|---|---|
| Front desk | Room overview, room search and CSV export, overlapping-reservation protection, walk-in and reserved check-in, room transfers, checkout, and housekeeping |
| Guest identity | Independent stay references and repeat guest links for new arrivals |
| Financial records | Captured nightly rates, deposits, receipt references, administrator-recorded open-credit refunds and numbered invoices |
| Administration | Room, staff, driver and budget screens, and authorized refunds |

Reception handles day-to-day room and stay operations. Administration handles records and open-credit refunds. Historical stays without a folio still require reconciliation. [Module status](docs/engineering/MODULE_STATUS.md) · [Report catalog](docs/engineering/REPORT_CATALOG.md)

## Technology

Java 21, Swing and FlatLaf provide the desktop application. JDBC and MySQL 8.4 handle persistence. Maven builds the managed JAR, PowerShell packages Windows distributions, and GitHub Actions checks Windows startup, MySQL workflows and secrets.

```mermaid
flowchart LR
    A[Swing desktop] --> B[Account and stay operations]
    B --> C[JDBC transactions]
    C --> D[(MySQL 8.4)]
    E[Maven build] --> F[jpackage Windows distribution]
```

```mermaid
flowchart LR
    R[Reserve or walk in] --> I[Check in and open folio]
    I --> P[Record receipts]
    P --> X[Settle and issue invoice]
    X --> H[Mark room dirty]
    H --> C[Record cleaning]
```

[Architecture](docs/engineering/ARCHITECTURE.md) · [Database relationships and financial rules](docs/engineering/FOLIOS_AND_GUESTS.md) · [Operator walkthrough](docs/engineering/OPERATIONS.md)

## Download and installation

**No public binary release is available.** Local development artifacts are unsigned and the deployment verdict is HOLD. The [installation guide](docs/engineering/INSTALLATION_GUIDE.md) explains the Windows installers, portable ZIP and separate JAR distribution. A managed Windows package bundles Java. The JAR requires Java 21. All distributions require a separately provisioned MySQL instance for live operations.

Use the [database guide](docs/engineering/DATABASE.md) to create a disposable schema, apply the migrations, configure HMS_DB_URL, HMS_DB_USER and HMS_DB_PASSWORD, and enroll accounts interactively. See the [version history](CHANGELOG.md) for changes. Do not enter real hotel records in the development build.

## Developer setup

For MySQL 8.4 alongside XAMPP on Windows, see the [local setup and secure launcher](docs/engineering/DATABASE.md#local-windows-setup).

```powershell
git clone https://github.com/Ir786106/Hotel-Management-System.git
cd Hotel-Management-System
mvn --batch-mode clean verify
java -jar .\target\hotel-management-0.1.0-SNAPSHOT.jar
```

Use Git LFS to obtain the complete historical art set if needed. The managed build uses selected assets and can build without the three large historical GIFs.

- `mvn verify` runs graphical smoke checks when a desktop is available.
- `bash scripts/test-fixture.sh` uses a disposable MySQL container for operations and financial regression tests. It requires Docker, Bash, Maven and OpenSSL.
- On Windows x64 with PowerShell 7 and Java 21, `./scripts/package-managed.ps1` builds the portable app image and ZIPs. Add `-Installer` on a machine with compatible WiX 3 tooling for EXE and MSI generation. [Packaging details](docs/engineering/DEPLOYMENT.md)

```text
src/Hotel/Management/System/   Swing screens and JDBC-backed operations
database/migrations/          Additive account, reservation and finance migrations
scripts/                      Builds, packaging and disposable MySQL tests
tests/                        Offline and integration regressions
docs/engineering/              Setup, architecture and verification
docs/screenshots/              Actual application captures
```

## Troubleshooting and roadmap

If sign-in is unavailable, check the database instance, environment settings and account migration. If financial views cannot load, apply every migration documented for the current source. Keep `lib` beside the JAR. Consult the [security policy](SECURITY.md) before sharing logs.

Legacy financial reconciliation, broader permissions, remaining reporting, signing, and clean-machine installation acceptance are open. [Implementation report](docs/engineering/FINAL_MODERNIZATION_REPORT.md)

[Official branding and asset provenance](assets/branding/README.md)

## Contributions and licensing

Maintainer: [Ir786106](https://github.com/Ir786106). Reproduce issues with synthetic data and include the build version and relevant redacted diagnostics. There is no first-party license declaration. Consult the [dependency inventory](docs/engineering/DEPENDENCIES.md) and verify artwork and redistribution obligations before publishing binary packages.

![Animated blue divider](docs/assets/readme-footer.svg)

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/banner-dark.svg">
  <img src="docs/assets/banner-light.svg" alt="Hotel Management System, Windows desktop property management" width="1200" height="300">
</picture>

# Hotel Management System

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/typing-dark.svg">
  <img src="docs/assets/typing-light.svg" alt="Built with Java Swing, JDBC and MySQL" width="600" height="46">
</picture>

A Windows hotel front desk for a single property. Reception staff can book rooms, check guests in and out, and track receipts. Administrators maintain property records and record refunds. MySQL holds the operational records.

[![Java 21](https://img.shields.io/badge/Java-21-2563EB?style=flat-square)](#technology) [![Swing and FlatLaf](https://img.shields.io/badge/Desktop-Swing%20%2B%20FlatLaf-0F172A?style=flat-square)](#technology) [![MySQL](https://img.shields.io/badge/MySQL-8.4-2563EB?style=flat-square)](#database-and-configuration) [![JDBC](https://img.shields.io/badge/Data-JDBC-0F172A?style=flat-square)](#architecture) [![Maven](https://img.shields.io/badge/Build-Maven-2563EB?style=flat-square)](#build-and-run) [![Windows x64](https://img.shields.io/badge/Desktop-Windows%20x64-0F172A?style=flat-square)](#installation) [![Git LFS](https://img.shields.io/badge/Assets-Git%20LFS-0F172A?style=flat-square)](#build-and-run)

[![Windows build](https://github.com/Ir786106/Hotel-Management-System/actions/workflows/windows-build.yml/badge.svg?branch=main)](https://github.com/Ir786106/Hotel-Management-System/actions/workflows/windows-build.yml) [![Release](https://img.shields.io/github/v/release/Ir786106/Hotel-Management-System?include_prereleases&style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/releases) [![Downloads](https://img.shields.io/github/downloads/Ir786106/Hotel-Management-System/total?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/releases) [![Stars](https://img.shields.io/github/stars/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System) [![Forks](https://img.shields.io/github/forks/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/forks) [![Open issues](https://img.shields.io/github/issues/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/issues) [![Open PRs](https://img.shields.io/github/issues-pr/Ir786106/Hotel-Management-System?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/pulls) [![Last commit](https://img.shields.io/github/last-commit/Ir786106/Hotel-Management-System/main?style=flat-square)](https://github.com/Ir786106/Hotel-Management-System/commits/main/)

**Beta · development and synthetic evaluation.** Live hotel deployment remains on hold. [Release status](docs/engineering/RELEASE_STATUS.md)

[Download Java beta](https://github.com/Ir786106/Hotel-Management-System/releases/tag/v0.1.2-beta.1) · [Windows installation](#installation) · [Screenshot gallery](docs/engineering/SCREENSHOTS.md) · [Documentation](#documentation) · [Report a bug](https://github.com/Ir786106/Hotel-Management-System/issues/new?template=bug_report.yml) · [Request a feature](https://github.com/Ir786106/Hotel-Management-System/issues/new?template=feature_request.yml) · [Browse source](src/Hotel/Management/System)

## Contents

[About](#about) · [Features and roles](#features-and-roles) · [Showcase](#showcase) · [Technology](#technology) · [Architecture](#architecture) · [Database design](#database-design) · [Installation](#installation) · [Database and configuration](#database-and-configuration) · [Build and run](#build-and-run) · [Testing and performance](#testing-and-performance) · [Security and limitations](#security-and-limitations) · [Troubleshooting](#troubleshooting) · [Roadmap and changelog](#roadmap-and-changelog) · [Documentation](#documentation) · [Contributing and license](#contributing-and-license)

## About

A front desk has to answer three related questions quickly: which room can be assigned, which guest is staying in it, and what has been recorded against that stay. Separate registers can lose the connection between these answers, especially when reservations overlap or a room changes hands.

The project brings availability, dated bookings, stays and recorded settlement into a desktop workflow. Its engineering focus is keeping room and stay changes consistent under concurrent use, preserving historic financial records, and presenting unavailable data clearly when a database connection fails.

## Features and roles

| Workflow | Reception | Administration |
|---|---|---|
| Daily operations | Room overview, search, cleaning updates and CSV export | Create room records |
| Reservations and guests | Filter, create, cancel and check in bookings. Register walk-ins, transfer rooms and close stays | — |
| Team and transport | Read scoped employee, manager, department and transport views | Add employees, manage driver records and update budgets |
| Guest accounts | Record deposits and externally received payments. Review pending amounts and folio totals. Issue an invoice at checkout | Record externally returned payments against open folio credit |
| Authentication | Sign in as `RECEPTION` | Sign in as `ADMIN` |

The desktop enforces role checks in operational classes and exposes role-specific navigation. Initial account enrollment runs through authorized database access. Theme preference is local to the desktop. [Module status](docs/engineering/MODULE_STATUS.md) · [Operator walkthrough](docs/engineering/OPERATIONS.md) · [Report catalog](docs/engineering/REPORT_CATALOG.md)

## Showcase

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/after/Desktop-dark.png">
  <img src="docs/screenshots/after/Desktop-light.png" alt="Front desk dashboard with room metrics and role-specific navigation" width="1100">
</picture>

The artwork uses genuine Swing captures from the offline smoke fixture. Dashes indicate room metrics that were unavailable.

| Sign-in | Reservations |
|---|---|
| [![Staff sign-in form](docs/screenshots/after/Login-offline.png)](docs/screenshots/after/Login-offline.png) | [![Reservation toolbar with search, status and date filters](docs/screenshots/after/Reservations-offline.png)](docs/screenshots/after/Reservations-offline.png) |
| [Rooms and housekeeping](docs/screenshots/after/Module-Room.png) · [Walk-in check-in](docs/screenshots/after/Module-NewCustomer.png) | [Check-out](docs/screenshots/after/CheckOut-offline.png) · [Folio reconciliation](docs/screenshots/after/Folio-reconciliation-offline.png) |

<details>
<summary>Play the desktop tour and open the full gallery</summary>

![Animated sequence of the sign-in, front desk and checkout windows in the offline fixture](docs/assets/offline-tour.gif)

This is a short sequence of real application windows. See the [full gallery](docs/engineering/SCREENSHOTS.md) for administration, employees, transport, budgets, refunds and both themes.

</details>

### Startup and database setup

| Branded startup | Guided database setup |
|---|---|
| [![Startup splash with the official app icon](docs/screenshots/after/Startup-splash.png)](docs/screenshots/after/Startup-splash.png) | [![Database setup form with empty password fields](docs/screenshots/after/Database-setup.png)](docs/screenshots/after/Database-setup.png) |

## Technology

| Layer | Tools |
|---|---|
| Desktop | Java 21, Swing and FlatLaf 3.6.2 |
| Persistence | MySQL 8.4, JDBC and Connector/J 26.10.0 |
| Build and distribution | Maven, PowerShell 7, jpackage and WiX 3 for Windows installers |
| Verification | GitHub Actions, Gitleaks, Java smoke tests and disposable MySQL integration fixtures |

## Architecture

```mermaid
flowchart LR
    User["Reception or administration"] --> UI["Swing windows and workspace"]
    UI --> Service["Accounts, reservations, stay operations and folios"]
    Service --> Session["Role checks"]
    Service --> JDBC["Database connection and JDBC transactions"]
    JDBC --> DB[("MySQL 8.4")]
    Schema["SQL bootstrap and V001–V005"] --> DB
```

Room allocation is checked when a booking or arrival is committed, so a screen showing availability can recover from another operator assigning the room first. Folios capture the nightly rate at arrival. Payments, refunds and issued invoice totals stay distinct. Swing workers handle redesigned data operations, and screens report unavailable results rather than inventing counts. [Architecture](docs/engineering/ARCHITECTURE.md) · [UI engineering report](docs/engineering/UI_UX_MODERNIZATION_REPORT.md)

<details>
<summary>Follow one stay from booking to housekeeping</summary>

```mermaid
flowchart LR
    A["Reservation or walk-in"] --> B["Check in and open folio"]
    B --> C["Record deposit and receipts"]
    C --> D["Validate zero balance"]
    D --> E["Issue invoice and close stay"]
    E --> F["Mark room dirty"]
    F --> G["Record cleaning"]
```

Checkout issues the invoice, closes the stay and releases the room in one transaction.

</details>

## Database design

```mermaid
erDiagram
    ROOM ||--o{ ROOM_RESERVATION : allocated_to
    CUSTOMER o|--o| ROOM_RESERVATION : checked_in_as
    GUEST_PROFILE ||--o{ GUEST_STAY : linked_to
    CUSTOMER ||--o| GUEST_STAY : identifies
    CUSTOMER ||--o| STAY_FOLIO : owns
    STAY_FOLIO ||--o{ FOLIO_RECEIPT : records
    FOLIO_RECEIPT ||--o{ FOLIO_REFUND : credited_by
    STAY_FOLIO ||--o| STAY_INVOICE : settled_by
    STAY_INVOICE ||--o{ INVOICE_NIGHT : itemized_by
```

The legacy `customer` table holds stay records. New stays can link to a separate guest profile. A reservation may have no stay before check-in. This diagram shows declared relationships in the booking and finance modules. The core bootstrap also defines room, employee, driver and department records, and V001 creates the separate account table. [Schema and data dictionary](docs/engineering/SCHEMA_REFERENCE.md) · [Financial and identity rules](docs/engineering/FOLIOS_AND_GUESTS.md)

## Installation

| Distribution | Availability |
|---|---|
| Java beta | [Application JAR, POM and checksums](https://github.com/Ir786106/Hotel-Management-System/releases/tag/v0.1.2-beta.1). Build from the tag to stage its runtime dependencies. |
| Windows EXE, MSI and portable ZIP | Unsigned local development distributions. Build with the [Windows packaging instructions](docs/engineering/DEPLOYMENT.md). Public installer distribution awaits redistribution review. |
| Build from source | Java 21, Maven and a graphical desktop for Swing. Use Windows x64 with PowerShell 7 and WiX 3 for the optional installer build. Use MySQL 8.4 for live functionality. |

## Database and configuration

The current source build opens a branded splash followed by the sign-in screen. Choose **Connect or set up database**. Select **Connect an existing database** to enter an already provisioned runtime password, or **Set up local database** to initialize and enroll accounts. The wizard also opens with `--setup` in the current Windows launcher. The older published Java beta uses the [separate Windows launcher workflow](docs/engineering/DATABASE.md).

Use a separate MySQL 8.4 service on loopback port **3307**. Keep XAMPP/MariaDB independent. The wizard requires your current MySQL root password for initialization. It verifies the target and initializes an empty schema. Back up and review any existing schema before changing it.

| Account | Purpose | Password |
|---|---|---|
| MySQL `root` | Authorize setup only | Current MySQL administrator password |
| `hms_app` | Local database connection | At least 8 characters |
| `hotel-admin` | Staff sign-in as administrator | 8–128 characters for a new passphrase |
| `front-desk` | Staff sign-in as receptionist | 8–128 characters for a new passphrase |

Use separate credentials and enter them privately. Setup preserves existing staff and database passwords. [Database setup and manual migrations](docs/engineering/DATABASE.md)

| Variable | Purpose |
|---|---|
| `HMS_DB_URL` | JDBC endpoint, for example `jdbc:mysql://127.0.0.1:3307/hotelMS` |
| `HMS_DB_USER` | Dedicated runtime account |
| `HMS_DB_PASSWORD` | Runtime credential supplied privately |
| `HMS_CURRENCY` | Development currency used for newly created folios. Defaults to USD. |

## Build and run

These commands reproduce the public beta. To try the current splash and in-app setup flow, build the default branch and run the JAR named by the version in [pom.xml](pom.xml).

```powershell
git clone https://github.com/Ir786106/Hotel-Management-System.git
cd Hotel-Management-System
git checkout v0.1.2-beta.1
mvn --batch-mode clean verify
java -jar .\target\hotel-management-0.1.2-beta.1.jar
```

Keep the generated `target/lib` directory beside the JAR. Git LFS is needed for the historical large artwork, which the managed build does not load. To build the Windows app image and ZIPs, run `./scripts/package-managed.ps1` in PowerShell 7 after building. Add `-Installer` with WiX 3 available to build both installer formats.

<details>
<summary>Repository layout</summary>

```text
src/Hotel/Management/System/   Swing views, role checks and JDBC operations
database/migrations/          Account, reservation, folio and identity migrations
scripts/                      Build, Windows packaging and disposable MySQL tests
tests/                        Smoke and application integration checks
docs/engineering/              Setup, architecture and verification
docs/screenshots/              Real application captures from test fixtures
.github/workflows/            Windows, MySQL, secret scanning and package publishing
```

</details>

## Testing and performance

| Check | How to reproduce or inspect |
|---|---|
| Offline smoke tests | `mvn --batch-mode verify` on a graphical desktop |
| MySQL integration | `bash scripts/test-fixture.sh` with Docker, Bash, Maven, Java 21 and OpenSSL |
| CI evidence | [Beta Windows, MySQL and Gitleaks run](https://github.com/Ir786106/Hotel-Management-System/actions/runs/47388198807) |
| Package evidence | [Beta Maven publication run](https://github.com/Ir786106/Hotel-Management-System/actions/runs/47388509802) |

The MySQL fixture exercises collision handling, transfers, rollback, settlement and restore with synthetic records. The managed JAR skips legacy animations and keeps data operations off the UI thread where redesigned. Startup and memory benchmarks and coverage percentages have not been published. [QA and traceability](docs/engineering/QA_AND_TRACEABILITY.md)

## Security and limitations

Accounts use salted PBKDF2-HMAC-SHA256 with 600,000 iterations. Use a dedicated MySQL account, keep credentials in process configuration, and publish only synthetic screenshots. The desktop uses reusable JDBC credentials, so a multi-workstation production rollout still needs a server-side authorization boundary and operational review. Follow the [security policy](SECURITY.md) for private reporting.

Historical stays without a folio need reconciliation. The app records payments and refunds from external sources. A payment gateway, independent guest history workspace and reservation calendar are outside the current beta. Financial summaries group recorded amounts by currency and need separate accounting review.

## Troubleshooting

<details>
<summary>Sign-in unavailable or database connection refused</summary>

Confirm `MySQL84` is running and listening on the configured loopback endpoint. Check the runtime account, launcher environment and whether V001 through V005 were applied. Use the secure setup workflow for private password entry. [Database troubleshooting](docs/engineering/DATABASE.md)

</details>

<details>
<summary>The JAR opens with missing dependencies, or packaging fails</summary>

Use Java 21 and run Maven verify to populate the adjacent `lib` directory. Use PowerShell 7 for Windows packaging and compatible WiX 3 tooling for MSI or EXE generation. [Installation and recovery](docs/engineering/INSTALLATION_GUIDE.md)

</details>

## Roadmap and changelog

Current priorities are legacy reconciliation, end-to-end live role testing, installer signing and redistribution review. A broader reporting and accessibility matrix remains open. [Release status](docs/engineering/RELEASE_STATUS.md) · [Version history](CHANGELOG.md)

## Documentation

| For | Read |
|---|---|
| Operators | [Installation](docs/engineering/INSTALLATION_GUIDE.md) · [Operations](docs/engineering/OPERATIONS.md) |
| Developers | [Architecture](docs/engineering/ARCHITECTURE.md) · [Database setup and backups](docs/engineering/DATABASE.md) · [Dependencies](docs/engineering/DEPENDENCIES.md) |
| Reviewers | [Module status](docs/engineering/MODULE_STATUS.md) · [UI modernization](docs/engineering/UI_UX_MODERNIZATION_REPORT.md) · [Documentation verification](docs/engineering/README_MODERNIZATION_REPORT.md) |

## Contributing and license

Maintained by [Ir786106](https://github.com/Ir786106). For public support, report a reproducible issue with synthetic data, version information and redacted logs. Read [CONTRIBUTING](CONTRIBUTING.md) before opening a pull request. Security reports belong in a private maintainer channel.

No first-party license has been declared. Review the [dependency inventory](docs/engineering/DEPENDENCIES.md) and [branding provenance](assets/branding/README.md) for third-party terms and supplied artwork. This project uses Java, FormDev FlatLaf, Maven and MySQL tooling.

[Star the repository on GitHub](https://github.com/Ir786106/Hotel-Management-System) to follow its progress.

![Animated blue divider](docs/assets/readme-footer.svg)

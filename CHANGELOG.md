# Changelog

## Unreleased

- Added a branded startup splash and an in-app local database connection and setup flow.
- Packaged schema resources and added inline password validation with a retryable setup window.

- Reorganized the public README, theme-aware presentation, setup links and repository templates.

## v0.1.2-beta.1

- Changed the minimum for new application and MySQL runtime passwords to eight characters.
- Added a public Java beta and GitHub Maven package.
- Unified the desktop workspace with collapsible navigation, FlatLaf themes, room and reservation filters, and updated forms.
- Added the private Windows database setup wizard and runtime launcher.

## Earlier development


- Integrated the supplied seven-size icon into the application, installer and README.
- Added maintained Windows EXE, MSI, portable ZIP and JAR ZIP packaging with checksums and extracted startup verification.

- Replaced the animated route chooser with a database-backed front-desk overview and responsive layout. Added offline feedback and sign-out.
- Added dated room bookings, conflict checking, cancellation and reserved arrival on MySQL. Added a disposable legacy column migration and restore test.
- Added CSV export for room status and availability search, using the current result set and a new output file.
- Unified reception and administrator sign-in through the existing login screen. Added session checks to operational reads and restricted front-desk display of employee salary, identity numbers and guest identifiers.
- Replaced the rs2xml dependency with a scoped, read-only table model. Retired the machine-specific Launch4j configuration.
- Added a managed Maven build, a Windows application image build, an optional MSI path, checksums, and a GitHub Actions workflow. Added offline and synthetic MySQL test coverage.

See the [release status](docs/engineering/RELEASE_STATUS.md) for executed checks and remaining gates.

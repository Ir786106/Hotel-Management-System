# Changelog

## Unreleased

- Integrated the supplied seven-size icon into the application, installer and README.
- Added maintained Windows EXE, MSI, portable ZIP and JAR ZIP packaging with checksums and extracted startup verification.

- Replaced the animated route chooser with a database-backed front-desk overview and responsive layout. Added offline feedback and sign-out.
- Added dated room bookings, conflict checking, cancellation and reserved arrival on MySQL. Added a disposable legacy column migration and restore test.
- Added CSV export for room status and availability search, using the current result set and a new output file.
- Unified reception and administrator sign-in through the existing login screen. Added session checks to operational reads and restricted front-desk display of employee salary, identity numbers and guest identifiers.
- Replaced the rs2xml dependency with a scoped, read-only table model. Retired the machine-specific Launch4j configuration.
- Added a managed Maven build, a Windows application image build, an optional MSI path, checksums, and a GitHub Actions workflow. Added offline and synthetic MySQL test coverage.

The published baseline is commit 1961b721. See the release status for executed checks and remaining gates.

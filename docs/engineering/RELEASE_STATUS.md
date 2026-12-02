# Release status

**HOLD for hotel deployment.** The current build is for engineering and synthetic-data evaluation. Publishing requires owner approval and completion of applicable verification.

| Area | Status |
|---|---|
| Build | Java 21 offline JAR and Windows app image generated. The build emits SHA-256 sums for distribution files |
| UI | Search Room and Checkout handle missing data safely in the smoke test. Dashboard shows an unavailable state with no fabricated values. A full display, keyboard and accessibility matrix is open |
| Access | Password derivation verified by smoke tests. Unified sign-in and role boundaries are present. Full role matrix, password reset, account lockout and attributable activity remain open |
| SQL workflows | Transaction boundaries exist for walk-in allocation, room move and checkout. The MySQL 8.4 fixture passed contention, overlapping bookings, reserved check-in, rollback, move, checkout and housekeeping |
| Data migration | Clean bootstrap, account and reservation migrations, legacy customer alias backfill and synthetic restore checked. Broader historical data cutover and an operational recovery drill remain open |
| Booking and finance | Dated booking and reserved arrivals implemented. Repeat guest profiles and immutable folios, tax, invoices, payments and refunds remain open. Existing balances are estimates |
| Reports | Current room status and limited legacy views. See the report catalog for all 50 requested items |
| Dependencies | JDBC driver upgraded on the Maven path. The offline script still packages the tracked Connector/J 9.1.0. Its Oracle advisory and redistribution review remain release blockers |
| Delivery | Portable application image and a development MSI were generated with WiX validation. The MSI extracted and its extracted launcher passed startup verification. Signing and a clean Windows install/upgrade/uninstall sequence remain open |
| CI | Windows build and disposable MySQL jobs configured. Hosted execution requires an authorized remote change |
| Publication | Remote main was fetched and its README-only update was merged locally. No push, tag or GitHub release made |

Optional inventory, multi-property and integration features have no release commitment. Dashboard occupancy uses all physical rooms as the denominator. It carries no availability forecast, trend or revenue claims.

The current provisional score is 54/100 against the original 34/100 baseline. See the [QA and traceability report](QA_AND_TRACEABILITY.md) for the deductions, and the [module register](MODULE_STATUS.md) for scope.

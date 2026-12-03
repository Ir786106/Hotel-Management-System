# Phase 2 modernization checkpoint

**Deployment verdict: HOLD.** This local milestone delivers independent guest visits and transactional financial records for new stays. It does not complete the enterprise brief. Keep usage on synthetic data.

Initial local and remote main baseline was `b97ccc47ef435f7e95b123e8b010b7a12e03a957`. The published baseline scored 54/100. The local feature branch is `feature/phase-2-enterprise-modernization`. Implementation commit: `4b9a70fb52177348eaef776471ba0c5a947b936e`. Public main and its verified hosted pipeline were not changed. The owner approval prerequisite for publication remains in place.

## Issue traceability

| Prior finding | Phase 2 status | Evidence and remaining scope |
|---|---|---|
| B04, guest number doubles as visit key | Verified for new arrivals | Reserved-arrival and walk-in visits reused one guest profile with distinct stay keys. Historical guest mapping, profile maintenance and a history screen remain open |
| F01, integer and mutable balance arithmetic | Verified in new folios | Fractional charges and receipts reconciled exactly. Legacy ancillary calculations remain outside the milestone |
| F02, current rate used for settlement | Partial | Receipt references, fixed captured rates, partial payments, capped open-credit refunds and nightly invoices verified. Taxes, discounts, extra charges, post-checkout corrections and formal revenue recognition remain open |
| B01/B02/B03, room and stay writes | Regression verified | Contention, check-in, move, exact-zero checkout, invoice creation and housekeeping were exercised. Historical data cutover and a wider concurrency matrix remain open |
| S04, operation-level permission gaps | Partial | Refund recording requires administration role and records actor and reason. Broader role permissions, account lifecycle and security event history remain open |
| R02, migration and restore | Partial | Fresh V001–V005 schema, repeated V003 and existing legacy alias rerun. Synthetic dump restored with matching guest links, receipts, refunds, invoices and existing counts. No production-like full migration or interrupted-DDL verification |
| Q01/Q02, offline checkout and room search | Regression verified | Offline graphical smoke suite, with additional refund and reconciliation windows |

All legacy issue details remain in [QA and audit traceability](QA_AND_TRACEABILITY.md). See [20-module status](MODULE_STATUS.md) and the [50-report registry](REPORT_CATALOG.md). The finance window separates deposits, payments, refunds, net receipts, issued invoices, and open balances by currency. It does not provide a tax, expense, or revenue-recognition report.

## Implementation and verification

- Java Swing and Java 21 retained, with no added third-party dependencies or changes to licensing. New use cases share the existing JDBC transaction boundary. The owner must still confirm binary redistribution rights.
- Added three migrations and new folio, guest, refund and administrator UI code. Existing SQL bootstrap and V001/V002 were retained. Changes to the checkout, pending-amount, walk-in, reservation, staff admin and finance screens expose the new paths.
- Clean Maven verify and JAR startup check passed. The graphical suite verified sign-in and recoverable offline states for the existing and added screens. The [financial design and data model](FOLIOS_AND_GUESTS.md) describe the development business-date, pricing and identity defaults.
- MySQL 8.4.13 tests passed for allocation and reservation concurrency, rollback, room transfers, housekeeping, confirmed-arrival lifecycle, repeated guest visits, immutable captured price, payment retry, refund authority and cap, unique invoice and currency-grouped reconciliation. Tests restored a synthetic backup into a separate schema and compared financial totals and operational records.
- Local WiX MSI and bundled application image generated. The bundled launcher passed its startup check. Installer signing, real installation, upgrade and uninstall were outside this fixture.
- Offline captures: [Refund entry](../screenshots/Refunds-offline.png), [Checkout](../screenshots/CheckOut-offline.png), [Folio reconciliation](../screenshots/Folio-reconciliation-offline.png). A full manual operator, accessibility and scaling suite remains unexecuted. The image previews use synthetic or unavailable data.
- Performance comparison is limited to retaining the prior resource selection and asynchronous loads in new windows. No latency, memory or large-dataset benchmarks were measured in this milestone.

## Provisional quality score

**60/100**, using the previous scorecard. The database category moved from 5 to 7 due to verified additive structures and restore evidence. Business workflows moved from 6 to 8 because new and returning visits use stable identities and settlement paths. Finance moved from 2 to 4 because fixture totals reconcile and the application refuses unresolved balances. Other scores are carried forward without claiming further verification. The full platform, access matrix and production workflows remain incomplete.

## Installation and next gate

Use the [database guide](DATABASE.md) to provision a disposable MySQL 8.4 database and apply V001 through V005. Set the documented external database variables, enroll accounts and confirm the development folio currency. Use the [deployment guide](DEPLOYMENT.md) for Maven, Windows JAR and installer generation. Existing stays without reliable rates or receipts need reconciliation before settlement.

The next critical work is a previewable historical migration with source mapping, followed by approval of accounting policies, reservation amendments, full access controls and the remaining module and report work. Multi-property, cloud sync, OTAs, online payments and AI remain deferred. Hosted CI for Phase 2, production-operator acceptance and full Windows installation, upgrade and uninstall remain outstanding. No release tag or public push was made.

# QA and audit issue traceability

## Executed checks

| Check | Result |
|---|---|
| JDK 21 PowerShell build and packaged classpath entrypoint | Passed. Login visibly opened via the smoke test |
| Maven 3.9.11 verify with Connector/J 26.10.0 | Passed, including offline Swing checks in the Windows desktop session |
| Monetary validation, hash derivation, CSV encoding and empty-state guards | Passed |
| MySQL 8.4.13 fresh bootstrap and account migration, including repeat execution | Passed |
| Live unified account lookup, role mismatch, wrong passphrase and signed-out service access | Passed on synthetic accounts |
| Concurrent allocation, duplicate-insert rollback, move, checkout, cleaning and actual room counts | Passed on a clean synthetic schema |
| Concurrent dated bookings, adjacent dates and reserved arrival | Passed. The walk-in room picker and dashboard excluded the promised room |
| Additive migration of historical customer spellings | Preview, apply and apply again succeeded. Original values and nulls matched |
| Synthetic dump and restore | Room, stay, account and reservation counts and deposit sum matched in a separate schema |
| Native package verification | Verified SHA-256 manifest, standard WiX MSI validation, administrative extraction and startup of the extracted EXE. Full install/upgrade/uninstall remain open |
| Git LFS and secret scans | LFS passed. Redacted history and publication-eligible small-file scan passed. Whole-directory scan flagged ignored material and was not used as publication evidence |

The application JAR dropped from 89,780,110 bytes at the preceding baseline to 1,994,839 bytes in the clean managed build (97.8% smaller) with unused large animation assets excluded. This measures package size. No controlled latency, heap, throughput or DPI benchmark was run. The captures are synthetic/offline renders of the actual windows.

## Audit issue map

| Issue | Current status | Evidence or remaining gate |
|---|---|---|
| S01 | Verified | Bound account lookup and live accepted/wrong-passphrase checks |
| S02 | Partial | Randomized hash and role recognition verified. Production plaintext-account cutover and reset remain open |
| S03 | Verified for current source | External JDBC environment and redacted publishable source/history scan |
| B01 | Verified on fixture | Two competing walk-in claims produce one committed stay |
| B02 | Verified on fixture | Atomic stay closure and dirty-room release. Full folio settlement absent |
| B03 | Partial | Valid room move and old-room release verified. Full room-move history remains open |
| F01 | Partial | Exact decimal validation and sample balance tested. Comprehensive monetary review remains open |
| F02 | Open | No rate snapshots or folio/payment ledger |
| S04 | Partial | Signed-out service access rejected. Complete permission matrix and mainframe lifecycle open |
| S05 | Partial | Identified auth, checkout/search/pickup paths use bound parameters. Full review remains open |
| S06 | Partial | Guest ID masking and staff projections improved. Retention and audit controls open |
| D01 | Verified on fixture | Fresh schema registration + additive alias copy and repeat run |
| D02 | Partial | Canonical guest listing query and masked identifiers. UI data-backed walkthrough pending |
| D03 | Verified on fixture | Canonical room move executed with matching schema |
| D04 | Partial | Fresh driver columns exist. Legacy driver migration and full flow untested |
| D05 | Partial | Canonical checkout balance verified. Deposit summary and pending screen live walkthrough pending |
| B04 | Open | Independent guest and stay IDs absent |
| B05 | Verified on fixture | Dirty room release and eligible housekeeping transition |
| F03 | Partial | Fresh department key and decimal upsert. Legacy conflicts and concurrent admin operations untested |
| Q01 | Verified | Offline checkout confirmation stays disabled |
| Q02 | Verified | Room Search renders recoverable offline state |
| R01 | Partial | Java 21 Maven and PowerShell builds, app image and MSI generation passed. Clean install gates remain |
| R02 | Partial | Additive alias migration and synthetic restoration verified. Broader legacy upgrade and recovery runbook validation open |
| Q03 | Partial | Money bounds and required forms improved in selected workflows |
| Q04 | Partial | Retry/error state on dashboard, checkout and search. Legacy dialogs remain |
| Q05 | Partial | Room Search uses canonical lowercase names. Cross-platform runtime CI pending |
| P01 | Partial | SwingWorker used on sign-in, checkout, dashboard, room search and export. Legacy EDT work remains |
| P02 | Partial | Scoped JDBC in list reads and stay services. Several administrative screens remain legacy |
| U01 | Partial | Login, dashboard and room search use layout managers. DPI matrix and other screens open |
| U02 | Partial | Dashboard sign-out disposes windows. Remaining legacy frame navigation |
| R04 | Partial | Adapter removed, Maven version pinned and verified. Offline driver advisory and SBOM/license review open |
| R03 | Partial | Developer and operator documentation added. Installer walkthrough open |
| R05 | Deferred | Single-property scope until core operations and finance pass |

## Quality score

**54/100 provisional**, using the original 100-point rubric. Synthetic evidence upgrades the earlier static assessment. Remaining deductions include architecture coverage, full-screen modernization, limited reservation scope and lack of a financial ledger, migration breadth and operator acceptance.

| Category | Score | Evidence or deduction |
|---|---:|---|
| Architecture | 6/10 | Scoped services for core stays and accounts, with legacy view-owned SQL |
| Java code | 6/10 | Exact amount and session tests. Validation and resource cleanup vary across screens |
| Swing | 5/8 | Resizable sign-in/dashboard and offline guards. Legacy frames remain |
| UI and UX | 5/10 | Five current offline captures, keyboard defaults for sign-in. Full DPI and operator checks pending |
| Database | 5/10 | Live migration and transactional tests. Normalized IDs, calendar view and complete upgrades open |
| Business workflows | 6/12 | MySQL walk-in and dated booking contention, moves, checkout and housekeeping passed. Workflow breadth remains limited |
| Security and privacy | 5/10 | Current account derivation, authorized stay reads and limited masking. Broader controls open |
| Performance | 3/7 | Smaller JAR and workers on selected screens. No realistic workload profile |
| Testing and reliability | 6/8 | Repeatable offline/MySQL and backup fixtures. Remaining workflow and compatibility tests open |
| Reports and finance | 2/5 | Verified counts and sample decimal balance. No invoice, payment or revenue reconciliation |
| Deployment | 2/5 | Runnable JAR, portable image and generated MSI. Clean install, upgrade and signed release pending |
| Documentation | 3/5 | Current setup, boundaries and release evidence documented. Full operator/manual coverage pending |

For the subsequent financial and guest-identity milestone, see the [Phase 2 implementation report](FINAL_MODERNIZATION_REPORT.md).

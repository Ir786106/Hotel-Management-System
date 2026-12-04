# Desktop UI modernization

## Baseline and issue register

| Severity | Baseline | Change |
|---|---|---|
| High | Reception and administration used fixed 1950×1090 windows and animated artwork. | Shared layout-managed workspace with a collapsible rail and contextual workflow windows. |
| High | Guest, staff, transport, room setup, stay edits, and budget views used fixed positions. | Reflowable forms, labelled controls, and shared read-only directories. |
| High | Legacy screens ran database operations on the Swing event thread and sometimes displayed exception text. | Redesigned screens run database work off the event thread and use actionable feedback. |
| Medium | Sign-in errors interrupted the user. | Inline validation and database availability messages, passphrase reveal, and disabled repeat submission. |
| Medium | Tables used disconnected headers and limited filters. | Sortable tables, reservation search and date/status filters, and room grid with explicit occupancy and cleaning labels. |
| Medium | Explicit colors and bespoke controls prevented application-wide theme changes. | FlatLaf and centralized styling for colors, typography, inputs and navigation. |

## Screen inventory

| Screen or path | Status | Evidence and limits |
|---|---|---|
| Splash, sign-in, administrator reauthentication | PARTIAL | Packaged sign-in and official icon verified. Authentication service checked with synthetic MySQL. Live laptop login and administrator handoff were not exercised. |
| Front desk, former reception menu | VERIFIED | Navigation, collapse, window sizes, role visibility and unavailable metrics covered by smoke. Dashboard room counts covered with synthetic MySQL. |
| Reservations | PARTIAL | Offline launch verified. MySQL reservation contention, date adjacency and reserved arrival passed. Populated filter combinations need live UI coverage. |
| Room search, rooms and housekeeping | PARTIAL | Offline feedback verified. MySQL eligibility and housekeeping passed. Populated grid selection and CSV through the UI need coverage. |
| Walk-in check-in, checkout and stay updates | PARTIAL | Windows launch, checkout stays disabled without a balance, and MySQL verifies stay and settlement behavior. End-to-end GUI workflows need coverage. |
| Guests and stays | PARTIAL | Window launch and masked projection inspected. Repeat guest identity and independent stays verified in MySQL. |
| Employees, managers, departments, transport | PARTIAL | Offline launch verified. Populated searching and sorting still need interactive coverage. |
| Administration, add room, add employee, manage driver, budgets | PARTIAL | Role-specific links and all windows launch. Full form submissions were not driven through the GUI. |
| Pending amount, folio reconciliation, folio refunds | PARTIAL | Windows launch. Posted totals, exact settlement and refund arithmetic verified with the fixture. |
| Local setup wizard | IMPLEMENTED BUT UNVERIFIED | Uses the shared look and feel. Private live setup was outside the fixture. |
| About and theme preferences | PARTIAL | Live theme switching verified. About and preference recovery in a fresh process lack dedicated coverage. |

## Design system

FlatLaf 3.6.2 provides Swing component delegates. `AppTheme` applies Segoe UI, light and dark palettes and preferences. `Ui` provides page headings, muted text, cards, forms, scroll panes, read-only table workflows and background-action handling. `Workspace` owns navigation, current location, business date, profile menu and status feedback.

| Token | Light | Dark |
|---|---|---|
| Canvas | `#F1F5F9` | `#111827` |
| Surface | `#FFFFFF` | `#1E293B` |
| Text | `#0F172A` | `#F8FAFC` |
| Secondary text | `#475569` | `#CBD5E1` |
| Rail | `#0F243C` | `#0B1425` |
| Primary | `#1D4ED8` | `#1D4ED8` |

The design uses 14-logical-pixel body text, 26-pixel page headings, 12- and 24-pixel spacing, and 38-pixel table rows. Statuses include text. Enter, Escape, Ctrl+F and Ctrl+R are scoped to relevant actions. The theme switch updates open windows. Motion effects beyond look-and-feel feedback were deferred.

## Verification and open work

- [Before/after and theme screenshots](SCREENSHOTS.md) are generated from real offline Swing windows with no operational data.
- Java 21 Maven verify and screen-launch checks passed. Swing frame sizes exercised were 1024×768, 1280×720, 1366×768, 1600×900, 1920×1080, and 2560×1440. The same smoke suite passed with Java2D launch overrides of 100%, 125%, 150%, 175%, and 200%. Physical monitor testing and native Windows scale changes remain open.
- Disposable MySQL 8.4.13 passed contention and rollback, reservations, guest identity, folios, receipts, refunds, reconciliation, and dump/restore.
- Calculated contrast ratios for the centralized samples are 16.30:1 for light body text, 6.92:1 for light secondary text, 16.96:1 for dark body text, 9.85:1 for dark secondary text on a card, 12.52:1 for the rail and 6.70:1 for the primary button. This samples token pairs and does not certify all interaction states.
- Relative performance and memory benchmarks, screen reader testing and a complete keyboard-only workflow pass remain open.
- Reservation calendar and independently navigable guest history are deferred. Workflow windows remain contextual and preferences are exposed in the workspace and sign-in windows.
- Binary publication remains subject to distribution rights and clean-machine installation validation.

## Evidence-based score

**77/100**, provisional. Deductions reflect missing interaction and platform evidence.

| Category | Score | Basis |
|---|---:|---|
| Visual design | 13/15 | Actual light and dark previews, conventional workflow windows |
| Layout | 8/10 | Reflow and scrolling, incomplete small-display walkthrough |
| Consistency | 9/10 | Shared components, separate first-run presentation |
| Typography | 5/5 | Common font and heading scale |
| Navigation | 8/10 | Role gating and collapse exercised, contextual windows |
| Workflows | 11/15 | Backend regression coverage, several GUI paths unverified |
| Responsive behavior | 7/10 | Six logical sizes exercised, partial DPI evidence |
| Accessibility | 7/10 | Labels, focus and scoped shortcuts, no full audit |
| Performance | 3/5 | Background workers, no timing or memory baseline |
| Animation and feedback | 3/5 | Loading and error states, motion deferred |
| Branding and icons | 3/5 | Official icon verified, full module icon set deferred |

## Windows packaging and publication

The Java 21 managed build produced a runnable JAR ZIP, an application image, a portable ZIP, a Windows x64 MSI, a setup EXE, and SHA-256 checksums. Both ZIPs passed checksum and launch checks. Administrative MSI extraction and the extracted launcher passed. The EXE installer was generated and hashed. Normal installation, desktop shortcuts, upgrades, uninstallation and signing were outside this verification. WiX emitted shortcut validation warnings.

The verification target is GitHub main. [Hosted workflow and exact commit results](https://github.com/Ir786106/Hotel-Management-System/actions/workflows/windows-build.yml). These artifacts are retained locally pending the release gates above.

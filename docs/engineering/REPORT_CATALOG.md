# Report catalog

Status describes implementation in the current source. Offline UI and export encoding were exercised. Live accuracy and real-world accounting rules require MySQL fixture and acceptance evidence.

| ID | Requested report | Current coverage |
|---|---|---|
| RPT-001 | Daily Hotel Summary | Open |
| RPT-002 | Room Availability | Room Search: current clean/vacant, bed filter and CSV (up to 500 rows). Confirmed bookings protect availability. A date-grid report remains open. |
| RPT-003 | Room Occupancy | Dashboard: current occupied count and physical occupancy percentage. No history. |
| RPT-004 | Room Status | Room view: occupancy, condition, rate and bed type with CSV. |
| RPT-005 | Occupancy Trends | Open |
| RPT-006 | Floor-wise Occupancy | Open |
| RPT-007 | Room Category Performance | Open |
| RPT-008 | Out-of-Service Rooms | Open |
| RPT-009 | Reservation Summary | Reservation list with reference, dates, room and current state. Grouped export remains open. |
| RPT-010 | Confirmed Reservations | Confirmed status appears on the reservation table. Dedicated filter and export remain open. |
| RPT-011 | Cancelled Reservations | Cancellation state is retained in the reservation table. Dedicated reporting remains open. |
| RPT-012 | No-Show Reservations | Open |
| RPT-013 | Upcoming Arrivals | Open |
| RPT-014 | Upcoming Departures | Open |
| RPT-015 | Reservation Calendar | Open |
| RPT-016 | Guest Directory | Customer Info: masked identifier and legacy customer rows. Distinct guest profiles remain open. |
| RPT-017 | Guest Stay History | Open |
| RPT-018 | Repeat Guests | Open |
| RPT-019 | Guest Registration | Open |
| RPT-020 | Current In-House Guests | Checkout and Pending Amount select active stays. Dedicated report remains open. |
| RPT-021 | Daily Check-In | Open |
| RPT-022 | Daily Check-Out | Open |
| RPT-023 | Walk-In Guests | Open |
| RPT-024 | Room Transfer History | Open |
| RPT-025 | Extended Stays | Open |
| RPT-026 | Late Check-Out | Open |
| RPT-027 | Daily Revenue | Open |
| RPT-028 | Monthly Revenue | Open |
| RPT-029 | Annual Revenue | Open |
| RPT-030 | Outstanding Balances | Pending Amount and Folio reconciliation show balances for new folios. Historical balances remain excluded. |
| RPT-031 | Payment Summary | New-folio receipts by currency. Date and method filters remain open. |
| RPT-032 | Payment Method Analysis | Open |
| RPT-033 | Deposit Summary | Folio reconciliation shows deposits, later payments and issued-invoice totals separately. |
| RPT-034 | Refund Report | Open-credit refund totals appear separately by currency. Dedicated itemized refund report remains open. |
| RPT-035 | Tax Summary | Open |
| RPT-036 | Discount Summary | Open |
| RPT-037 | Invoice Register | Open |
| RPT-038 | Expense Report | Open |
| RPT-039 | Department Budget | Department and Budget screens show and write department allocations. No actual expense comparison. |
| RPT-040 | Budget Versus Actual | Open |
| RPT-041 | ADR and RevPAR Analysis | Open |
| RPT-042 | Employee Directory | Employee Info and Manager Info show staff lists without salaries and government identifiers. |
| RPT-043 | Employee Shift Report | Open |
| RPT-044 | Department Summary | Department screen shows current allocation rows. |
| RPT-045 | Housekeeping Performance | Open |
| RPT-046 | Maintenance History | Open |
| RPT-047 | Inventory Stock Report | Open |
| RPT-048 | Inventory Consumption | Open |
| RPT-049 | Transport and Pickup Report | Pickup screen lists drivers and car filters. Transport order history remains open. |
| RPT-050 | Security and Audit Log Report | Open |

Room exports contain the displayed, filtered room records, including room number, occupancy, condition, price and bed type. Reception access is required. There is no guest data in these exports. Finance report work depends on posted, immutable charges and payments, business-date filters and reproducible settlement policies.

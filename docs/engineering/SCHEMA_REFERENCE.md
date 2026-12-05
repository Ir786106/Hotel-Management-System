# Database schema reference

The local deployment targets MySQL 8.4 with InnoDB. Read the [bootstrap](../../My%20SQL.sql) and [migrations](../../database/migrations/) before changing a schema. The bootstrap defines the operational records, and V001 through V005 add accounts, bookings, folios, guest profiles and refunds. The [README diagram](../../README.md#database-design) shows declared relationships for stays and settlement. The database does not enforce an FK between legacy `customer.room` and `room.roomnumber`. Transactional application operations coordinate room assignment.

| Table | Key and purpose |
|---|---|
| `room` | Room number. Stores physical availability, cleaning state, bed type and rate. |
| `customer` | Stay number in the legacy `number` column. Stores room, check-in and checkout time, status and historical deposit. |
| `employee` | Employee identity. Stores job and staff contact details. Front-desk views omit identity and salary. |
| `driver` | Generated ID, with a unique vehicle plate. Stores transport and fare information. |
| `department` | Department name. Stores its recorded budget. |
| `app_account` | Username. Stores the salt, verifier, role and enabled state. |
| `room_reservation` | Reservation reference. Relates to a room and optionally a single checked-in stay. Indexes room, status and date range. |
| `guest_profile`, `guest_stay` | Normalized issuer/type/reference uniquely identify a profile. A stay link connects one customer row to a profile. |
| `stay_folio`, `folio_receipt` | Each new stay can have a folio. Receipts attach to the folio by stay number. |
| `stay_invoice`, `invoice_night` | One issued invoice per folio. Each line captures a charged night. |
| `folio_refund` | An external refund reference links the returned amount to its original receipt. |

Use the [database guide](DATABASE.md) for setup and backup planning. Review [financial rules](FOLIOS_AND_GUESTS.md) before reconciling legacy stays or deploying across time zones.

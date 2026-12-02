# Current architecture

```mermaid
flowchart LR
    User[Front desk or administrator] --> Swing[Swing frames]
    Swing --> Worker[SwingWorker for sign-in dashboard and room operations]
    Worker --> Services[Accounts StayOperations DashboardMetrics RoomCondition]
    Swing --> Legacy[Remaining legacy frame queries]
    Services --> JDBC[Scoped JDBC connections]
    Legacy --> JDBC
    JDBC --> MySQL[(MySQL)]
```

The current package is Hotel.Management.System. Database opens externally configured connections. Service-level room transitions and account authentication are separated from their frames. Several legacy screens still own SQL and block while loading, which limits the architectural score.

| Table | Ownership and purpose |
|---|---|
| app_account | Username, verifier, role and enabled state |
| room | Room key, occupancy marker, cleaning condition, current rate and bed type |
| customer | Active or closed legacy stay with room, contact data, deposit and text timestamps |
| room_reservation | Room, arrival/departure, booking reference, status, stay link |
| employee | Staff directory keyed by ID |
| driver | Transport record with stable ID and unique vehicle plate on fresh installation |
| department | Department name and budget on fresh installation |

The logical association is customer.room to room.roomnumber. The legacy customer key still serves both guest identity and stay identity. Reservations reference the room and, on check-in, the legacy stay row. Folio, invoice, payment and refund tables remain open.

| Local role | Exposed behavior |
|---|---|
| RECEPTION | Dashboard, room search, check-in, room move, checkout, housekeeping and directory views |
| ADMIN | Employee, driver, room and budget administration through the management window |
| Signed out | Account authentication through sign-in |

Check-in claims a vacant clean room with a conditional write, inserts the customer record, then commits. Room move validates the current active stay, claims the target and releases the old room in the same transaction. Checkout reloads the estimate and closes the stay while releasing the room as dirty. Dated reservations synchronize using the same room row lock, and a reserved arrival updates the booking and inserts a stay in one transaction. Marking a vacant dirty room clean makes it assignable again. Tests must show these actions remain consistent on the supported MySQL server.

For future expansion, separate guest, stay, folio and payment identifiers. Use property business dates and nightly rate snapshots. Preserve this separation in reports and rollback procedures.

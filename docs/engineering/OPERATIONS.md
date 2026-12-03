# Operator walkthrough for synthetic data

1. Start the Windows launcher or run the application JAR using the authorized database environment. Sign in. A reception user sees the front desk overview. An administrator reaches the administration window.
2. In Administration, create a clean available room and configure its rate. Enter a decimal department budget when using the budget screen.
3. In Reception, choose **Room** for the room and housekeeping view. Use the available-room filter for clean vacant rooms. CSV export writes the displayed rows to a new file name.
4. For a synthetic walk-in, open **New Customer Form**, choose a clean vacant room, enter a fictional document reference and deposit, and save. Use the same document type, issuing country and reference for a returning guest. Each visit has its own stay number.
5. For a room move, use **Update Room**, load the active stay, select or enter the eligible destination and save. Reload to verify the occupied and dirty room states.
6. Open **Check Out**, load the active stay and review the displayed balance. Confirmation is unavailable while a positive estimate is outstanding or details fail to load. Checkout uses the rate captured at arrival and recorded receipts. Record payment for money already received and reuse the same external receipt reference if retrying. Exact settlement issues a numbered invoice. Credit balances and historical stays without a folio require reconciliation.
7. After checkout, use **Room** to select the vacant dirty room and mark it clean. Use **Refresh** on the dashboard to see the state change.
8. Return to the dashboard and sign out. The application closes its remaining windows and returns to sign-in.

The dashboard's physical occupancy is occupied rooms divided by all rooms, rounded to a whole percentage. Ready to assign means vacant, clean and free of upcoming confirmed reservations. For zero rooms, occupancy is undefined. An unavailable data source is shown explicitly instead of populating cards.

## Reservations

Open **Reservations** from Reception, enter a room, guest and arrival/departure dates, and save. A dated reservation uses a half-open interval. For example, a guest arriving on another guest's departure date does not overlap. Cancellations stay in the list with their updated state.

Select a confirmed booking and use **Check in** when the local date is within the stay and the room is clean. Confirm the guest fields and deposit to create the active stay. The departure and confirmation remain available in Reservations. Arrival creates a folio and a guest link. The development build remains on HOLD for real hotel data.

A legacy walk-in has no scheduled release date. To protect confirmed reservations, a walk-in or room move cannot claim a room with any upcoming confirmation, and a currently occupied room cannot be offered for future booking. Booking amendments, hotel timezone configuration and an availability calendar remain open.

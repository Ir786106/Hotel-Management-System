package Hotel.Management.System;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class StayIntegration {
    private static final BigDecimal RATE = new BigDecimal("125.50");

    public static void main(String[] args) throws Exception {
        String url = System.getenv("HMS_DB_URL");
        if (url == null || !url.matches("jdbc:mysql://[^/?;]+/hms_test(?:\\?[^;]*)?")) {
            throw new IllegalArgumentException("Use a disposable MySQL schema named hms_test.");
        }
        try (var db = Database.open(); var stmt = db.createStatement()) {
            try (var row = stmt.executeQuery("SELECT DATABASE(), (SELECT COUNT(*) FROM room), (SELECT COUNT(*) FROM customer)")) {
                if (!row.next() || !"hms_test".equals(row.getString(1)) || row.getInt(2) != 0 || row.getInt(3) != 0) {
                    throw new IllegalStateException("A clean synthetic hms_test schema is required.");
                }
            }
            stmt.executeUpdate("""
                    INSERT INTO room (roomnumber, availability, cleaning_status, price, bed_type) VALUES
                    ('TEST-A', 'Available', 'Clean', 125.50, 'Single Bed'),
                    ('TEST-B', 'Available', 'Clean', 125.50, 'Single Bed')
                    """);
        }
        verifyAccounts();
        try {
            StayOperations.activeCustomers();
            throw new AssertionError("Signed-out stay access must be denied");
        } catch (SQLException expected) {
            require(expected.getMessage().contains("authorized session"), "signed-out access is rejected at the service");
        }
        Session.signIn("integration-reception", Accounts.Role.RECEPTION);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var start = new CountDownLatch(1);
            var first = pool.submit(() -> allocate(start, "guest-a", "TEST-A"));
            var second = pool.submit(() -> allocate(start, "guest-b", "TEST-A"));
            start.countDown();
            boolean a = first.get(15, TimeUnit.SECONDS);
            boolean b = second.get(15, TimeUnit.SECONDS);
            require(a != b, "exactly one stay may claim a room");
            String winner = a ? "guest-a" : "guest-b";
            require(StayOperations.activeCustomers().equals(java.util.List.of(winner)), "competing write left one active stay");

            require(!allocate(new CountDownLatch(0), winner, "TEST-B"), "duplicate guest insertion must fail");
            require(roomState("TEST-B").equals("Available/Clean"), "failed final write must roll back room claim");
            StayOperations.update(winner, "TEST-A", "TEST-B", "Synthetic Guest", RATE);
            require(roomState("TEST-A").equals("Available/Dirty"), "room move marks previous room dirty");
            require(roomState("TEST-B").equals("Occupied/Clean"), "room move claims destination");

            var balance = StayOperations.balance(winner);
            require(balance.pending().equals(new BigDecimal("0.00")), "fractional deposit balances exactly");
            StayOperations.checkout(balance);
            require(StayOperations.activeCustomers().isEmpty(), "checkout closes the stay");
            require(roomState("TEST-B").equals("Available/Dirty"), "checkout marks room dirty");
            RoomCondition.markClean("TEST-B");
            require(roomState("TEST-B").equals("Available/Clean"), "housekeeping makes room assignable");

            var metrics = DashboardMetrics.load();
            require(metrics.total() == 2 && metrics.available() == 1 && metrics.occupied() == 0
                    && metrics.dirtyVacant() == 1, "dashboard counts reconcile with room states");
            System.out.println("PASS MySQL contention, rollback, room move, checkout, housekeeping and dashboard counts");
            var today = java.time.LocalDate.now();
            var arrival = today.plusDays(3);
            var departure = arrival.plusDays(2);
            var reserveStart = new CountDownLatch(1);
            var reservationOne = pool.submit(() -> reserve(reserveStart, arrival, departure));
            var reservationTwo = pool.submit(() -> reserve(reserveStart, arrival.plusDays(1), departure.plusDays(1)));
            reserveStart.countDown();
            String firstRef = reservationOne.get(15, TimeUnit.SECONDS);
            String secondRef = reservationTwo.get(15, TimeUnit.SECONDS);
            require((firstRef == null) != (secondRef == null), "exactly one overlapping reservation commits");
            String winnerRef = firstRef == null ? secondRef : firstRef;
            var winning = RoomReservations.list().stream().filter(booking -> booking.reference().equals(winnerRef)).findFirst().orElseThrow();
            String adjacent = RoomReservations.reserve("TEST-B", "Synthetic Adjacent", winning.departure(), winning.departure().plusDays(1));
            require(!allocate(new CountDownLatch(0), "walk-in-conflict", "TEST-B"), "walk-in cannot consume promised availability");
            require(RoomSearch.find(null, true).getRowCount() == 0, "availability search excludes promised room");
            require(DashboardMetrics.load().available() == 0, "walk-in dashboard count matches availability");
            RoomReservations.cancel(winnerRef);
            RoomReservations.cancel(adjacent);
            String arrivalToday = RoomReservations.reserve("TEST-B", "Synthetic Arrival", today, today.plusDays(1));
            RoomReservations.checkIn(arrivalToday, "Synthetic", "DOC-42", "Unspecified", "Synthetic", new BigDecimal("25.50"));
            require(RoomReservations.list().stream().anyMatch(booking -> booking.reference().equals(arrivalToday)
                    && "CHECKED_IN".equals(booking.status())), "reserved arrival updates reservation state");
            String reservedStay = StayOperations.activeCustomers().getFirst();
            var unpaid = StayOperations.balance(reservedStay);
            require(unpaid.pending().equals(new BigDecimal("100.00")), "opening deposit is allocated separately");
            rejectsSql(() -> StayOperations.checkout(unpaid), "unpaid checkout");
            try (var db = Database.open(); var change = db.prepareStatement("UPDATE room SET price = 200.00 WHERE roomnumber = 'TEST-B'")) {
                change.executeUpdate();
            }
            require(StayOperations.balance(reservedStay).pending().equals(new BigDecimal("100.00")), "catalog changes cannot reprice a folio");
            StayOperations.recordPayment(reservedStay, "synthetic-receipt", "100.00");
            StayOperations.recordPayment(reservedStay, "synthetic-receipt", "100.00");
            rejectsSql(() -> StayOperations.recordPayment(reservedStay, "synthetic-receipt", "1.00"), "conflicting receipt retry");
            var settled = StayOperations.balance(reservedStay);
            require(settled.pending().signum() == 0 && settled.folio().receipts().compareTo(RATE) == 0, "idempotent payment settlement");
            long invoice = StayOperations.checkout(settled);
            rejectsSql(() -> StayOperations.checkout(settled), "duplicate invoice");
            try (var db = Database.open(); var query = db.prepareStatement("""
                    SELECT i.total, n.amount FROM stay_invoice i JOIN invoice_night n USING (invoice_number)
                    WHERE i.invoice_number = ?
                    """)) {
                query.setLong(1, invoice);
                try (var row = query.executeQuery()) {
                    require(row.next() && row.getBigDecimal(1).compareTo(RATE) == 0
                            && row.getBigDecimal(2).compareTo(RATE) == 0 && !row.next(), "invoice preserves captured nightly rate");
                }
            }
            System.out.println("PASS immutable nightly rate, receipt retry, exact settlement and unique invoice");
            RoomCondition.markClean("TEST-B");
            String repeatStay = StayOperations.registerWalkIn("Synthetic", " doc-42 ", "Synthetic Arrival",
                    "Unspecified", "Synthetic", "TEST-B", new BigDecimal("205.00"));
            require(!repeatStay.equals(reservedStay), "repeat visit has a distinct stay key");
            try (var db = Database.open(); var query = db.prepareStatement("""
                    SELECT COUNT(*), COUNT(DISTINCT guest_id) FROM guest_stay WHERE stay_number IN (?, ?)
                    """)) {
                query.setString(1, reservedStay);
                query.setString(2, repeatStay);
                try (var row = query.executeQuery()) {
                    require(row.next() && row.getInt(1) == 2 && row.getInt(2) == 1, "repeat visit links to same guest");
                }
            }
            var credit = StayOperations.balance(repeatStay);
            require(credit.pending().compareTo(new BigDecimal("-5.00")) == 0, "opening credit is preserved");
            rejectsSql(() -> StayOperations.checkout(credit), "credit checkout");
            var refundReceipt = new FolioRefunds.Receipt("deposit:" + repeatStay, repeatStay, "TEST-B",
                    new BigDecimal("205.00"), credit.folio().currency());
            rejectsSql(() -> FolioRefunds.record(refundReceipt, "refund-001", "5.00", "Synthetic credit"), "reception refund");
            Session.signIn("integration-admin", Accounts.Role.ADMIN);
            require(FolioRefunds.openReceipts().contains(refundReceipt), "administration can select original receipt");
            rejectsSql(() -> FolioRefunds.record(refundReceipt, "refund-001", "6.00", "Synthetic credit"), "refund exceeds credit");
            FolioRefunds.record(refundReceipt, "refund-001", "5.00", "Synthetic credit");
            FolioRefunds.record(refundReceipt, "refund-001", "5.00", "Synthetic credit");
            Session.signIn("integration-reception", Accounts.Role.RECEPTION);
            StayOperations.checkout(StayOperations.balance(repeatStay));
            System.out.println("PASS authorized credit refund, cap, idempotent retry and settlement");
            var reconciliation = TotalIncome.loadTotals();
            require(reconciliation.getRowCount() == 1, "one configured currency in the fixture");
            String[] totals = {"356.00", "100.00", "5.00", "451.00", "451.00", "0.00", "0.00"};
            for (int i = 0; i < totals.length; i++) {
                require(new BigDecimal(totals[i]).compareTo((BigDecimal) reconciliation.getValueAt(0, i + 1)) == 0,
                        "reconciliation field " + reconciliation.getColumnName(i + 1));
            }
            System.out.println("PASS currency-grouped deposits, refunds, receipts, invoices and open-balance reconciliation");
            System.out.println("PASS repeat guest identity and independent stay keys");
            require(roomState("TEST-B").equals("Available/Dirty"), "reserved stay has normal checkout");
            System.out.println("PASS concurrent reservations, adjacent dates, walk-in protection and reserved arrival");
        } finally {
            Session.signOut();
        }
    }

    private static void rejectsSql(SqlAction operation, String description) throws Exception {
        try {
            operation.run();
            throw new AssertionError("Expected refusal: " + description);
        } catch (SQLException expected) {
            // Expected transactional refusal.
        }
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws Exception;
    }

    private static String reserve(CountDownLatch start, java.time.LocalDate arrival, java.time.LocalDate departure)
            throws InterruptedException {
        start.await();
        try {
            return RoomReservations.reserve("TEST-B", "Synthetic Booking", arrival, departure);
        } catch (SQLException rejected) {
            return null;
        }
    }

    private static void verifyAccounts() throws Exception {
        char[] phrase = java.util.UUID.randomUUID().toString().toCharArray();
        byte[] salt = new byte[16];
        new java.security.SecureRandom().nextBytes(salt);
        try (var db = Database.open(); var insert = db.prepareStatement(
                "INSERT INTO app_account (username,password_salt,password_hash,role) VALUES (?, ?, ?, ?)")) {
            insert.setString(1, "integration-admin");
            insert.setBytes(2, salt);
            insert.setBytes(3, Accounts.derive(phrase, salt));
            insert.setString(4, "ADMIN");
            insert.executeUpdate();
            require(Accounts.authenticate("integration-admin", phrase, null) == Accounts.Role.ADMIN,
                    "unified sign-in recognizes administrator");
            require(Accounts.authenticate("integration-admin", phrase, Accounts.Role.RECEPTION) == null,
                    "incompatible role rejected");
            require(Accounts.authenticate("integration-admin", new char[]{'x'}, null) == null,
                    "wrong password rejected");
        } finally {
            java.util.Arrays.fill(phrase, '\0');
        }
    }

    private static boolean allocate(CountDownLatch start, String guest, String room) throws InterruptedException {
        start.await();
        try {
            StayOperations.checkIn("Synthetic", guest, "Synthetic Guest", "Unspecified", "Synthetic",
                    room, "2026-01-01 12:00:00", RATE);
            return true;
        } catch (SQLException rejected) {
            return false;
        }
    }

    private static String roomState(String room) throws SQLException {
        try (var db = Database.open(); var query = db.prepareStatement(
                "SELECT availability, cleaning_status FROM room WHERE roomnumber = ?")) {
            query.setString(1, room);
            try (var row = query.executeQuery()) {
                require(row.next(), "test room exists");
                return row.getString(1) + "/" + row.getString(2);
            }
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

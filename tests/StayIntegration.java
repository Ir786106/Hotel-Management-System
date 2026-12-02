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
            RoomReservations.checkIn(arrivalToday, "Synthetic", "Unspecified", "Synthetic", RATE);
            require(RoomReservations.list().stream().anyMatch(booking -> booking.reference().equals(arrivalToday)
                    && "CHECKED_IN".equals(booking.status())), "reserved arrival updates reservation state");
            String reservedStay = StayOperations.activeCustomers().getFirst();
            StayOperations.checkout(StayOperations.balance(reservedStay));
            require(roomState("TEST-B").equals("Available/Dirty"), "reserved stay has normal checkout");
            System.out.println("PASS concurrent reservations, adjacent dates, walk-in protection and reserved arrival");
        } finally {
            Session.signOut();
        }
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

package Hotel.Management.System;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class ModernizationSmoke {
    public static void main(String[] args) throws Exception {
        try {
            require(StayOperations.amount("12.34").equals(new BigDecimal("12.34")), "exact cents");
            require(StayOperations.amount("0").equals(new BigDecimal("0.00")), "zero scale");
            rejects("-1");
            rejects("0.001");
            rejects("100000000.00");
            rejects("NaN");
            char[] passphrase = {'f', 'i', 'x', 't', 'u', 'r', 'e'};
            byte[] salt = new byte[16];
            byte[] hash = Accounts.derive(passphrase, salt);
            require(Accounts.matches(passphrase, salt, hash), "matching passphrase");
            require(!Accounts.matches(new char[]{'x'}, salt, hash), "wrong passphrase");
            salt[0] = 1;
            require(!Accounts.matches(passphrase, salt, hash), "different salt");
            var arrival = java.time.LocalDate.of(2026, 1, 1);
            require(Folios.nights(arrival, arrival) == 1, "same-day minimum");
            require(Folios.nights(arrival, arrival.plusDays(3)) == 3, "elapsed stay nights");
            System.out.println("PASS exact-money validation and password derivation");
            var csv = java.nio.file.Files.createTempDirectory(java.nio.file.Path.of(args[0]), "csv-check");
            var output = csv.resolve("rooms.csv");
            RoomCsv.write(output, java.util.List.of(java.util.List.of("Room", "A,5", "=1+1")));
            require(java.nio.file.Files.readString(output).equals("\"Room\",\"A,5\",\"'=1+1\"\r\n"), "CSV escaping");
            try {
                RoomCsv.write(output, java.util.List.of());
                throw new AssertionError("CSV exporter must not overwrite an existing file");
            } catch (java.nio.file.FileAlreadyExistsException expected) {
                System.out.println("PASS room CSV escaping and non-overwrite");
            }
            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("SKIP Swing checks in headless environment");
                return;
            }
            require(new DashboardMetrics(3, 1, 2, 0).occupancyPercent().orElseThrow() == 67, "occupancy rounding");
            require(new DashboardMetrics(0, 0, 0, 0).occupancyPercent().isEmpty(), "undefined occupancy for empty hotel");
            Splash.main(new String[0]);
            await(() -> java.util.Arrays.stream(Window.getWindows()).anyMatch(w -> w instanceof Login && w.isShowing()));
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) {
                    if (window instanceof Login && window.isShowing()) {
                        var sizes = window.getIconImages().stream().map(img -> img.getWidth(null)).toList();
                        require(sizes.equals(java.util.List.of(16, 24, 32, 48, 64, 128, 256)), "official icon resources");
                        snapshot(window, args[0], "Login-offline");
                    }
                }
            });
            System.out.println("PASS packaged entrypoint reached visible login");
            var search = new AtomicReference<SearchRoom>();
            var checkout = new AtomicReference<CheckOut>();
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) window.dispose();
                Session.signIn("offline-fixture", Accounts.Role.RECEPTION);
                search.set(new SearchRoom());
                checkout.set(new CheckOut());
            });
            await(() -> labelContains(search.get(), "Rooms are unavailable"));
            await(() -> labelContains(checkout.get(), "Action unavailable"));
            SwingUtilities.invokeAndWait(() -> {
                JButton confirm = findButton(checkout.get(), "Confirm checkout");
                require(confirm != null && !confirm.isEnabled(), "cannot confirm an unloaded checkout");
                confirm.doClick(0);
                require(checkout.get().isShowing(), "offline checkout remains usable");
                snapshot(search.get(), args[0], "SearchRoom-offline");
                snapshot(checkout.get(), args[0], "CheckOut-offline");
            });
            System.out.println("PASS Search Room remains visible on missing configuration");
            System.out.println("PASS checkout stays disabled when no balance has loaded");
            var dashboard = new AtomicReference<Dashboard>();
            SwingUtilities.invokeAndWait(() -> {
                search.get().dispose();
                checkout.get().dispose();
                Session.signIn("offline-fixture", Accounts.Role.RECEPTION);
                dashboard.set(new Dashboard());
            });
            await(() -> labelContains(dashboard.get(), "Room overview unavailable"));
            SwingUtilities.invokeAndWait(() -> snapshot(dashboard.get(), args[0], "Dashboard-offline"));
            Session.signOut();
            System.out.println("PASS dashboard renders with unavailable metrics and no invented zero counts");
            var bookings = new AtomicReference<Reservations>();
            SwingUtilities.invokeAndWait(() -> {
                dashboard.get().dispose();
                Session.signIn("offline-fixture", Accounts.Role.RECEPTION);
                bookings.set(new Reservations());
            });
            await(() -> labelContains(bookings.get(), "Action could not be completed"));
            SwingUtilities.invokeAndWait(() -> snapshot(bookings.get(), args[0], "Reservations-offline"));
            Session.signOut();
            System.out.println("PASS Reservations opens with recoverable offline feedback");
            var refunds = new AtomicReference<RefundWindow>();
            var totals = new AtomicReference<TotalIncome>();
            SwingUtilities.invokeAndWait(() -> {
                bookings.get().dispose();
                Session.signIn("offline-fixture", Accounts.Role.ADMIN);
                refunds.set(new RefundWindow());
            });
            await(() -> labelContains(refunds.get(), "Refund unavailable"));
            SwingUtilities.invokeAndWait(() -> {
                var submit = findButton(refunds.get(), "Record refund");
                require(submit != null && !submit.isEnabled(), "refund stays disabled without an original receipt");
                snapshot(refunds.get(), args[0], "Refunds-offline");
                refunds.get().dispose();
                Session.signIn("offline-fixture", Accounts.Role.RECEPTION);
                totals.set(new TotalIncome());
            });
            await(() -> labelContains(totals.get(), "Folio totals unavailable"));
            SwingUtilities.invokeAndWait(() -> snapshot(totals.get(), args[0], "Folio-reconciliation-offline"));
            Session.signOut();
            System.out.println("PASS refund and folio reconciliation windows handle offline startup");
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) window.dispose();
            });
        }
    }

    private static void await(BooleanSupplier predicate) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
        var passed = new AtomicReference<>(false);
        do {
            SwingUtilities.invokeAndWait(() -> passed.set(predicate.getAsBoolean()));
            if (passed.get()) return;
            Thread.sleep(50);
        } while (System.nanoTime() < deadline);
        throw new AssertionError("Timed out waiting for the expected UI state");
    }

    private static void rejects(String value) {
        try {
            StayOperations.amount(value);
            throw new AssertionError("Invalid amount accepted: " + value);
        } catch (IllegalArgumentException | ArithmeticException expected) {
            return;
        }
    }

    private static boolean labelContains(Container root, String value) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && label.getText().contains(value)) return true;
            if (child instanceof Container container && labelContains(container, value)) return true;
        }
        return false;
    }

    private static JButton findButton(Container root, String name) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton button && name.equals(button.getText())) return button;
            if (child instanceof Container container) {
                JButton nested = findButton(container, name);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static void snapshot(Window window, String directory, String name) {
        var image = new BufferedImage(window.getWidth(), window.getHeight(), BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        try {
            window.printAll(graphics);
            ImageIO.write(image, "png", new File(directory, name + ".png"));
        } catch (java.io.IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        } finally {
            graphics.dispose();
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

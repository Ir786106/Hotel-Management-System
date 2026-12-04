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
            require(!Accounts.validNewPassword(passphrase, passphrase), "reject seven-character enrollment");
            var shortest = new char[Accounts.MIN_PASSWORD_LENGTH];
            require(Accounts.validNewPassword(shortest, shortest.clone()), "accept eight-character enrollment");
            var longest = new char[Accounts.MAX_PASSWORD_LENGTH];
            require(Accounts.validNewPassword(longest, longest.clone()), "accept 128-character enrollment");
            var oversized = new char[Accounts.MAX_PASSWORD_LENGTH + 1];
            require(!Accounts.validNewPassword(oversized, oversized), "reject oversized enrollment");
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
            SwingUtilities.invokeAndWait(() -> desktopWorkspace(args[0]));
            System.out.println("PASS workspace navigation, theme switching, responsive window sizes, and module launch");
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) window.dispose();
            });
        }
    }

    private static void desktopWorkspace(String output) {
        var reception = java.util.List.<java.util.function.Supplier<? extends JFrame>>of(
                Reservations::new, NewCustomer::new, CheckOut::new, Room::new, SearchRoom::new,
                CustomerInfo::new, UpdateCheck::new, Employee::new, ManagerInfo::new,
                Department::new, PickUp::new, PendingAmount::new, TotalIncome::new);
        var administration = java.util.List.<java.util.function.Supplier<? extends JFrame>>of(
                AddEmployee::new, AddRoom::new, AddDriver::new, Budget::new, RefundWindow::new);
        Session.signIn("offline-fixture", Accounts.Role.RECEPTION);
        Dashboard desk = new Dashboard();
        var toggle = namedButton(desk, "Toggle sidebar");
        require(toggle != null, "accessible sidebar control");
        boolean startingSidebar = AppTheme.collapsed();
        toggle.doClick(0);
        require(AppTheme.collapsed() != startingSidebar, "sidebar changes state");
        toggle.doClick(0);
        require(AppTheme.collapsed() == startingSidebar, "sidebar restores state");
        require(namedButton(desk, "Folio refunds") == null, "admin refunds hidden in front desk");
        var action = namedButton(desk, "Reservations");
        require(action != null, "reservation navigation exists");
        action.doClick(0);
        require(java.util.Arrays.stream(Window.getWindows()).anyMatch(window ->
                window instanceof Reservations && window.isShowing()), "navigation opens reservation window");
        namedButton(desk, "Overview").doClick(0);
        require(java.util.Arrays.stream(Window.getWindows()).noneMatch(window ->
                window instanceof Reservations && window.isShowing()), "overview closes module window");
        for (var size : new int[][]{{1024, 768}, {1280, 720}, {1366, 768}, {1600, 900}, {1920, 1080}, {2560, 1440}}) {
            desk.setSize(size[0], size[1]);
            desk.validate();
            require(desk.getContentPane().getWidth() > 700 && toggle.getWidth() > 0, "workspace layout at " + size[0]);
        }
        desk.setSize(1100, 700);
        boolean startingTheme = AppTheme.dark();
        var theme = findButton(desk, startingTheme ? "Light mode" : "Dark mode");
        require(theme != null, "theme control");
        if (startingTheme) theme.doClick(0);
        desk.validate();
        snapshot(desk, output, "Desktop-light");
        theme.doClick(0);
        require(AppTheme.dark(), "dark theme active");
        desk.validate();
        snapshot(desk, output, "Desktop-dark");
        for (var open : reception) {
            JFrame module = open.get();
            require(module.isShowing(), "visible reception module " + module.getTitle());
            snapshot(module, output, "Module-" + module.getClass().getSimpleName());
            module.dispose();
        }
        if (!startingTheme) theme.doClick(0);
        desk.dispose();
        Session.signIn("offline-fixture", Accounts.Role.ADMIN);
        Admin admin = new Admin();
        require(namedButton(admin, "Reservations") == null, "reception links hidden for administrator");
        snapshot(admin, output, "Administration");
        for (var open : administration) {
            JFrame module = open.get();
            require(module.isShowing(), "visible admin module " + module.getTitle());
            snapshot(module, output, "Module-" + module.getClass().getSimpleName());
            module.dispose();
        }
        admin.dispose();
        Session.signOut();
    }

    private static JButton namedButton(Container root, String name) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton button && name.equals(button.getAccessibleContext().getAccessibleName())) return button;
            if (child instanceof Container container) {
                JButton nested = namedButton(container, name);
                if (nested != null) return nested;
            }
        }
        return null;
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
            if (child instanceof JLabel label && label.getText() != null && label.getText().contains(value)) return true;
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

package Hotel.Management.System;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

class Workspace extends JFrame {
    record Destination(String label, String glyph, Supplier<? extends JFrame> open) {}

    private final JPanel navigation = new JPanel();
    private final JPanel main = new JPanel(new BorderLayout());
    private final JLabel context = new JLabel();
    private final JLabel brand = new JLabel() {
        @Override public void updateUI() {
            super.updateUI();
            setForeground(UIManager.getColor("Hotel.railText"));
            setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 16f));
        }
    };
    private final JButton overview = new JButton();
    private final JLabel feedback = Ui.muted(" ");
    private final java.util.List<JButton> items = new java.util.ArrayList<>();
    private final java.util.List<JLabel> groups = new java.util.ArrayList<>();
    private final Accounts.Role role;
    private final String workspace;
    private boolean collapsed = AppTheme.collapsed();
    private JFrame child;
    private Destination active;

    Workspace(String workspace, Accounts.Role role) {
        super("Hotel Management System — " + workspace);
        AppTheme.initialize();
        this.role = role;
        this.workspace = workspace;
        Branding.apply(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        var root = new JPanel(new BorderLayout());
        var sidebar = new JPanel(new BorderLayout(0, 12)) {
            @Override public void updateUI() {
                super.updateUI();
                setBackground(UIManager.getColor("Hotel.rail"));
            }
        };
        sidebar.setBorder(new EmptyBorder(16, 12, 16, 12));
        brand.setIcon(Branding.mark());
        brand.setIconTextGap(10);
        sidebar.add(brand, BorderLayout.NORTH);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setOpaque(false);
        overview.putClientProperty("destination", new Destination("Overview", "O", null));
        configureItem(overview);
        overview.addActionListener(event -> selectOverview());
        navigation.add(overview);
        var sidebarScroll = Ui.scroll(navigation);
        sidebarScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScroll.setOpaque(false);
        sidebarScroll.getViewport().setOpaque(false);
        sidebar.add(sidebarScroll, BorderLayout.CENTER);
        root.add(sidebar, BorderLayout.WEST);

        var bar = new JPanel(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        var toggle = new JButton("Menu");
        toggle.getAccessibleContext().setAccessibleName("Toggle sidebar");
        toggle.setToolTipText("Toggle sidebar");
        toggle.addActionListener(event -> {
            collapsed = !collapsed;
            AppTheme.rememberSidebar(collapsed);
            updateSidebar();
        });
        var left = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 0));
        left.add(toggle);
        left.add(context);
        bar.add(left, BorderLayout.WEST);
        var account = Session.current();
        var controls = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        var today = Ui.muted(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM")));
        today.setToolTipText("Local business date");
        controls.add(today);
        controls.add(AppTheme.toggle());
        var profile = new JButton(account == null ? "Session" : account.username());
        profile.setToolTipText(role == Accounts.Role.ADMIN ? "Administrator session" : "Reception session");
        var menu = new JPopupMenu();
        var roleItem = new JMenuItem(profile.getToolTipText());
        roleItem.setEnabled(false);
        menu.add(roleItem);
        if (role == Accounts.Role.RECEPTION) {
            var administration = new JMenuItem("Sign in to Administration");
            administration.addActionListener(event -> {
                if (!Session.hasRole(role)) return;
                closeChild();
                new Login2();
                dispose();
            });
            menu.add(administration);
        }
        var about = new JMenuItem("About Hotel Management System");
        about.addActionListener(event -> Branding.showAbout(this));
        menu.add(about);
        var logout = new JMenuItem("Sign out");
        logout.addActionListener(event -> {
            Session.signOut();
            for (Window window : Window.getWindows()) window.dispose();
            new Login();
        });
        menu.add(logout);
        profile.addActionListener(event -> {
            SwingUtilities.updateComponentTreeUI(menu);
            menu.show(profile, 0, profile.getHeight());
        });
        controls.add(profile);
        bar.add(controls, BorderLayout.EAST);
        main.add(bar, BorderLayout.NORTH);
        var status = new JPanel(new BorderLayout());
        status.setBorder(new EmptyBorder(6, 18, 10, 18));
        status.add(feedback);
        main.add(status, BorderLayout.SOUTH);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
        updateSidebar();
        selectOverview();
    }

    void group(String name, Destination... destinations) {
        if (!Session.hasRole(role)) return;
        var label = new JLabel(name) {
            @Override public void updateUI() {
                super.updateUI();
                setForeground(UIManager.getColor("Hotel.railText"));
                setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 11f));
            }
        };
        label.setBorder(new EmptyBorder(15, 8, 4, 4));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        groups.add(label);
        navigation.add(label);
        for (Destination destination : destinations) {
            var button = new JButton();
            button.putClientProperty("destination", destination);
            configureItem(button);
            button.addActionListener(event -> open(destination));
            navigation.add(button);
        }
        updateSidebar();
    }

    void showWorkspace(JComponent content) {
        main.add(Ui.scroll(content), BorderLayout.CENTER);
        var desktop = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(760, desktop.width), Math.min(480, desktop.height)));
        setSize(Math.min(1120, desktop.width), Math.min(760, desktop.height));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void open(Destination destination) {
        if (!Session.hasRole(role)) {
            feedback.setText("Sign in with the required role to open this workspace.");
            return;
        }
        if (destination.equals(active) && child != null && child.isShowing()) {
            child.toFront();
            return;
        }
        closeChild();
        JFrame next = destination.open().get();
        child = next;
        active = destination;
        next.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        next.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                if (child == next) selectOverview();
            }
        });
        feedback.setText(destination.label() + " opened in a separate window.");
        updateSidebar();
    }

    private void closeChild() {
        JFrame previous = child;
        child = null;
        if (previous != null) previous.dispose();
    }

    private void selectOverview() {
        closeChild();
        active = null;
        feedback.setText(" ");
        updateSidebar();
    }

    private void configureItem(JButton button) {
        button.setHorizontalAlignment(SwingConstants.LEADING);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        items.add(button);
    }

    private void updateSidebar() {
        navigation.setPreferredSize(new Dimension(collapsed ? 50 : 214,
                38 * items.size() + (collapsed ? 0 : groups.size() * 36)));
        brand.setText(collapsed ? "" : workspace);
        brand.setToolTipText(workspace);
        for (JLabel label : groups) label.setVisible(!collapsed);
        for (JButton button : items) {
            var page = (Destination) button.getClientProperty("destination");
            boolean selected = page.equals(active) || (page.open() == null && active == null);
            button.setText(collapsed ? page.glyph() : (selected ? ">  " : "    ") + page.label());
            button.getAccessibleContext().setAccessibleName(page.label());
            button.setToolTipText(page.label());
            button.putClientProperty("FlatLaf.style", selected
                    ? "background: #1d4ed8; foreground: #ffffff; hoverBackground: #1e40af; pressedBackground: #1e3a8a; borderColor: #60a5fa"
                    : "background: #132b46; foreground: #e0f2fe; hoverBackground: #223e60; pressedBackground: #29466a; borderColor: #132b46");
            button.setHorizontalAlignment(collapsed ? SwingConstants.CENTER : SwingConstants.LEADING);
        }
        context.setText(workspace + " / " + (active == null ? "Overview" : active.label()));
        navigation.revalidate();
        navigation.repaint();
    }
}

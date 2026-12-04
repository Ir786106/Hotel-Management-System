package Hotel.Management.System;

import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

final class AppTheme {
    static final int GAP = 12;
    static final int INSET = 24;
    private static final Preferences PREFS = Preferences.userNodeForPackage(AppTheme.class);
    private static boolean initialized;
    private static boolean sidebarCollapsed;

    private AppTheme() {}

    static void initialize() {
        if (!initialized) {
            sidebarCollapsed = PREFS.getBoolean("sidebarCollapsed", false);
            apply(PREFS.getBoolean("dark", false));
        }
    }

    static boolean dark() {
        return UIManager.getBoolean("Hotel.dark");
    }

    static boolean collapsed() {
        return sidebarCollapsed;
    }

    static void rememberSidebar(boolean collapsed) {
        sidebarCollapsed = collapsed;
        PREFS.putBoolean("sidebarCollapsed", collapsed);
    }

    static JButton toggle() {
        JButton toggle = new JButton(dark() ? "Light mode" : "Dark mode");
        toggle.addActionListener(event -> {
            apply(!dark());
            PREFS.putBoolean("dark", dark());
            for (Window window : Window.getWindows()) {
                if (window.isDisplayable()) SwingUtilities.updateComponentTreeUI(window);
            }
            toggle.setText(dark() ? "Light mode" : "Dark mode");
        });
        return toggle;
    }

    private static void apply(boolean dark) {
        try {
            UIManager.setLookAndFeel(dark ? "com.formdev.flatlaf.FlatDarkLaf" : "com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception unavailable) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception failure) {
                throw new IllegalStateException("Swing look and feel could not be initialized", failure);
            }
        }
        initialized = true;
        UIManager.put("Hotel.dark", dark);
        palette("Panel.background", dark, 0x111827, 0xF1F5F9);
        palette("Label.foreground", dark, 0xF8FAFC, 0x0F172A);
        palette("Hotel.surface", dark, 0x1E293B, 0xFFFFFF);
        palette("Hotel.border", dark, 0x475569, 0xCBD5E1);
        palette("Hotel.muted", dark, 0xCBD5E1, 0x475569);
        palette("Hotel.accent", dark, 0x93C5FD, 0x1D4ED8);
        palette("Hotel.rail", dark, 0x0B1425, 0x0F243C);
        palette("Hotel.railText", dark, 0xE2E8F0, 0xE0F2FE);
        palette("Component.focusColor", dark, 0x93C5FD, 0x2563EB);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 8);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Button.minimumHeight", 32);
        UIManager.put("Component.minimumWidth", 54);
        UIManager.put("defaultFont", new FontUIResource(new Font("Segoe UI", Font.PLAIN, 14)));
    }

    private static void palette(String key, boolean dark, int night, int day) {
        UIManager.put(key, new ColorUIResource(new Color(dark ? night : day)));
    }
}

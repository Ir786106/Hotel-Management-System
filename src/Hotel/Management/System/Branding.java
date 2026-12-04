package Hotel.Management.System;

import java.awt.Component;
import java.awt.Image;
import java.awt.Taskbar;
import java.awt.Window;
import java.util.List;
import java.util.Objects;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

final class Branding {
    private static final List<ImageIcon> ICONS = List.of(
            icon("icon/brand-16.png"), icon("icon/brand-24.png"), icon("icon/brand-32.png"),
            icon("icon/brand-48.png"), icon("icon/brand-64.png"), icon("icon/brand-128.png"),
            icon("icon/brand-256.png"));
    private static final List<Image> IMAGES = ICONS.stream().map(ImageIcon::getImage).toList();

    private Branding() {}

    static void apply(Window window) {
        window.setIconImages(IMAGES);
        if (Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) taskbar.setIconImage(IMAGES.getLast());
        }
    }

    static ImageIcon mark() {
        return ICONS.get(2);
    }

    static void showAbout(Component owner) {
        String version = Branding.class.getPackage().getImplementationVersion();
        JOptionPane.showMessageDialog(owner,
                "Hotel Management System\nVersion " + Objects.requireNonNullElse(version, "development") +
                        "\nMaintainer: Ir786106\nJava " + Runtime.version().feature() + " · Swing · MySQL",
                "About Hotel Management System", JOptionPane.INFORMATION_MESSAGE, ICONS.get(4));
    }

    private static ImageIcon icon(String path) {
        return new ImageIcon(Objects.requireNonNull(Branding.class.getClassLoader().getResource(path), path));
    }
}

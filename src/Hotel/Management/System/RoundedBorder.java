package Hotel.Management.System;

import javax.swing.border.Border;
import java.awt.*;

public class RoundedBorder extends Rectangle implements Border {
    private final int radius;

    // Correct constructor with integer parameter
    public RoundedBorder(int radius) {
        this.radius = radius;
    }

    // Returns the space to be left around the border
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(radius + 1, radius + 1, radius + 2, radius);
    }

    // Indicates whether the border is opaque
    @Override
    public boolean isBorderOpaque() {
        return false;
    }

    // Paints the rounded border
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
    }

    // Prevent misuse
    @Deprecated
    public void setBounds(int i, int i1, int i2, int i3) {
        throw new UnsupportedOperationException("setBounds is not applicable to RoundedBorder.");
    }
}

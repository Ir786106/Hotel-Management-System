package Hotel.Management.System;

import javax.swing.SwingUtilities;

public class Room extends SearchRoom {
    Room() {
        super(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Room::new);
    }
}

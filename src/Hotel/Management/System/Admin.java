package Hotel.Management.System;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Admin extends Workspace {
    public Admin() {
        super("Administration", Accounts.Role.ADMIN);
        var employee = new Destination("Add employee", "E", AddEmployee::new);
        var room = new Destination("Add room", "R", AddRoom::new);
        var driver = new Destination("Manage drivers", "D", AddDriver::new);
        var budget = new Destination("Department budgets", "B", Budget::new);
        var refunds = new Destination("Folio refunds", "F", RefundWindow::new);
        group("HOTEL RECORDS", employee, room, driver);
        group("FINANCE", budget, refunds);

        var page = new JPanel(new BorderLayout(0, 16));
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        page.add(Ui.heading("Administration overview"), BorderLayout.NORTH);
        var actions = Ui.surface(new GridLayout(0, 1, 0, 8));
        for (var destination : new Destination[]{employee, room, driver, budget, refunds}) {
            var button = new JButton(destination.label());
            button.addActionListener(event -> open(destination));
            button.setEnabled(Session.hasRole(Accounts.Role.ADMIN));
            actions.add(button);
        }
        var alignment = new JPanel(new BorderLayout());
        alignment.setOpaque(false);
        alignment.add(actions, BorderLayout.NORTH);
        page.add(alignment, BorderLayout.CENTER);
        showWorkspace(page);
    }

    public static void main(String[] args) { Splash.main(args); }
}

package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SearchRoom extends JFrame {
    private final JCheckBox available = new JCheckBox("Only available");
    private final JComboBox<String> bedType = new JComboBox<>(new String[]{"All bed types", "Single Bed", "Double Bed"});
    private final JTable table = Ui.table();
    private final JPanel cards = new JPanel(new GridLayout(0, 3, 8, 8));
    private final JPanel views = new JPanel(new CardLayout());
    private final JButton search = new JButton("Search");
    private final JButton export = new JButton("Export CSV");
    private final JLabel status = Ui.muted(" ");
    private SwingWorker<DefaultTableModel, Void> worker;

    SearchRoom() {
        this(false);
    }

    SearchRoom(boolean housekeeping) {
        super(housekeeping ? "Rooms and housekeeping" : "Search Room");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEADING));
        JLabel bedLabel = new JLabel("Bed type");
        bedLabel.setLabelFor(bedType);
        filters.add(bedLabel);
        filters.add(bedType);
        filters.add(available);
        filters.add(search);
        Ui.primary(search);
        var view = new JComboBox<>(new String[]{"Table view", "Room grid"});
        view.getAccessibleContext().setAccessibleName("Room view");
        view.addActionListener(event -> ((CardLayout) views.getLayout()).show(views,
                view.getSelectedIndex() == 0 ? "table" : "grid"));
        filters.add(view);
        var body = new JPanel(new BorderLayout(0, 8));
        var top = new JPanel(new BorderLayout());
        top.add(filters, BorderLayout.NORTH);
        if (housekeeping) {
            JButton clean = new JButton("Mark selected room clean");
            clean.addActionListener(event -> markClean(clean));
            var housekeepingActions = new JPanel(new FlowLayout(FlowLayout.LEADING));
            housekeepingActions.add(clean);
            top.add(housekeepingActions, BorderLayout.SOUTH);
        }
        var grid = new JPanel(new BorderLayout());
        grid.add(cards, BorderLayout.NORTH);
        views.add(Ui.scroll(table), "table");
        views.add(Ui.scroll(grid), "grid");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        body.add(top, BorderLayout.NORTH);
        body.add(views, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        JButton back = new JButton("Back");
        footer.add(status, BorderLayout.CENTER);
        JPanel footerActions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        footerActions.add(export);
        footerActions.add(back);
        export.setEnabled(false);
        export.addActionListener(event -> exportRooms());
        footer.add(footerActions, BorderLayout.LINE_END);
        body.add(footer, BorderLayout.SOUTH);
        search.addActionListener(event -> load());
        back.addActionListener(event -> dispose());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                if (worker != null) worker.cancel(true);
            }
        });
        getRootPane().setDefaultButton(search);
        String heading = housekeeping ? "Rooms and housekeeping" : "Search Room";
        Ui.form(this, heading, "Review room occupancy and cleaning status before assigning a room.", body, 1000, 610, false);
        load();
    }

    private void renderRooms(DefaultTableModel model) {
        table.setModel(model);
        cards.removeAll();
        for (int index = 0; index < model.getRowCount(); index++) {
            int row = index;
            var card = Ui.surface(new GridLayout(0, 1, 0, 4));
            card.add(new JLabel("Room " + model.getValueAt(row, 0)));
            card.add(Ui.muted(model.getValueAt(row, 4) + " · Rate " + model.getValueAt(row, 3)));
            card.add(new JLabel("Occupancy: " + model.getValueAt(row, 1)));
            card.add(new JLabel("Cleaning: " + model.getValueAt(row, 2)));
            var select = new JButton("Select room " + model.getValueAt(row, 0));
            select.addActionListener(event -> {
                int visible = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(visible, visible);
                status.setText("Room " + model.getValueAt(row, 0) + " selected.");
            });
            card.add(select);
            cards.add(card);
        }
        cards.revalidate();
        cards.repaint();
    }

    private void markClean(JButton button) {
        int row = table.getSelectedRow();
        if (row < 0 || !search.isEnabled()) {
            status.setText("Select a vacant dirty room after the list loads.");
            return;
        }
        String room = (String) table.getValueAt(row, 0);
        search.setEnabled(false);
        button.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                RoomCondition.markClean(room);
                return null;
            }
            @Override protected void done() {
                if (!isDisplayable()) return;
                button.setEnabled(true);
                search.setEnabled(true);
                try {
                    get();
                    load();
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Cleaning update interrupted. Reload rooms.");
                } catch (ExecutionException failure) {
                    status.setText("Room could not be updated. Check permissions and room state.");
                }
            }
        }.execute();
    }

    private void exportRooms() {
        if (!Session.hasRole(Accounts.Role.RECEPTION)) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("room-status.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        var file = chooser.getSelectedFile().toPath();
        var rows = new java.util.ArrayList<java.util.List<String>>();
        var headers = new java.util.ArrayList<String>();
        for (int column = 0; column < table.getColumnCount(); column++) headers.add(table.getColumnName(column));
        rows.add(headers);
        for (int index = 0; index < table.getRowCount(); index++) {
            var row = new java.util.ArrayList<String>();
            for (int column = 0; column < table.getColumnCount(); column++) {
                row.add(java.util.Objects.toString(table.getValueAt(index, column), ""));
            }
            rows.add(row);
        }
        export.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                RoomCsv.write(file, rows);
                return null;
            }
            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    get();
                    status.setText("Room status CSV saved.");
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Export interrupted.");
                } catch (ExecutionException failure) {
                    status.setText("Could not save CSV. Choose a new writable filename.");
                } finally {
                    export.setEnabled(search.isEnabled() && table.getRowCount() > 0);
                }
            }
        }.execute();
    }

    private void load() {
        if (!search.isEnabled()) return;
        String bed = bedType.getSelectedIndex() == 0 ? null : (String) bedType.getSelectedItem();
        boolean onlyAvailable = available.isSelected();
        search.setEnabled(false);
        export.setEnabled(false);
        renderRooms(RoomSearch.emptyModel());
        status.setText("Loading rooms…");
        worker = new SwingWorker<>() {
            @Override protected DefaultTableModel doInBackground() throws Exception {
                return RoomSearch.find(bed, onlyAvailable);
            }
            @Override protected void done() {
                if (isCancelled() || !isDisplayable()) return;
                try {
                    DefaultTableModel model = get();
                    renderRooms(model);
                    export.setEnabled(model.getRowCount() > 0);
                    status.setText(model.getRowCount() == 0 ? "No rooms match." : "Showing up to 500 matching rooms.");
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Search interrupted. Select Search to retry.");
                } catch (ExecutionException failure) {
                    renderRooms(RoomSearch.emptyModel());
                    status.setText("Rooms are unavailable. Check the database connection and select Search.");
                } finally {
                    search.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SearchRoom::new);
    }
}

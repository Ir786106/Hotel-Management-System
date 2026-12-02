package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SearchRoom extends JFrame {
    private final JCheckBox available = new JCheckBox("Only available");
    private final JComboBox<String> bedType = new JComboBox<>(new String[]{"All bed types", "Single Bed", "Double Bed"});
    private final JTable table = new JTable();
    private final JButton search = new JButton("Search");
    private final JButton export = new JButton("Export CSV");
    private final JLabel status = new JLabel(" ");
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
        if (housekeeping) {
            JButton clean = new JButton("Mark selected room clean");
            clean.addActionListener(event -> markClean(clean));
            filters.add(clean);
        }
        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        JButton back = new JButton("Back");
        footer.add(status, BorderLayout.CENTER);
        JPanel footerActions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        footerActions.add(export);
        footerActions.add(back);
        export.setEnabled(false);
        export.addActionListener(event -> exportRooms());
        footer.add(footerActions, BorderLayout.LINE_END);
        add(footer, BorderLayout.SOUTH);
        search.addActionListener(event -> load());
        back.addActionListener(event -> dispose());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                if (worker != null) worker.cancel(true);
            }
        });
        getRootPane().setDefaultButton(search);
        setSize(720, 460);
        setLocationRelativeTo(null);
        setVisible(true);
        load();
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
        status.setText("Loading rooms…");
        worker = new SwingWorker<>() {
            @Override protected DefaultTableModel doInBackground() throws Exception {
                return RoomSearch.find(bed, onlyAvailable);
            }
            @Override protected void done() {
                if (isCancelled() || !isDisplayable()) return;
                try {
                    DefaultTableModel model = get();
                    table.setModel(model);
                    export.setEnabled(model.getRowCount() > 0);
                    status.setText(model.getRowCount() == 0 ? "No rooms match." : "Showing up to 500 matching rooms.");
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Search interrupted. Select Search to retry.");
                } catch (ExecutionException failure) {
                    table.setModel(RoomSearch.emptyModel());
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

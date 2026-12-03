package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

final class RefundWindow extends JFrame {
    private final JComboBox<FolioRefunds.Receipt> receipts = new JComboBox<>();
    private final JTextField reference = new JTextField();
    private final JTextField amount = new JTextField();
    private final JTextField reason = new JTextField();
    private final JButton reload = new JButton("Reload receipts");
    private final JButton submit = new JButton("Record refund");
    private final JLabel status = new JLabel(" ");

    RefundWindow() {
        super("Record a refund of open folio credit");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel fields = new JPanel(new GridLayout(0, 1, 5, 5));
        fields.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        addField(fields, "Original receipt", receipts);
        addField(fields, "External refund reference", reference);
        addField(fields, "Refund amount", amount);
        addField(fields, "Reason", reason);
        fields.add(reload);
        fields.add(submit);
        fields.add(status);
        add(fields, BorderLayout.CENTER);
        reload.addActionListener(event -> load());
        submit.addActionListener(event -> submit());
        setSize(640, 425);
        setLocationRelativeTo(null);
        setVisible(true);
        load();
    }

    private void load() {
        run(FolioRefunds::openReceipts, (List<FolioRefunds.Receipt> items) -> {
            receipts.setModel(new DefaultComboBoxModel<>(items.toArray(FolioRefunds.Receipt[]::new)));
            status.setText(items.isEmpty() ? "No receipts on open folios." : "Select an original receipt.");
        });
    }

    private void submit() {
        var selected = (FolioRefunds.Receipt) receipts.getSelectedItem();
        if (selected == null) return;
        String id = reference.getText().strip();
        String value = amount.getText().strip();
        String why = reason.getText().strip();
        if (JOptionPane.showConfirmDialog(this, "Record an externally returned payment?", "Confirm refund",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        run(() -> {
            FolioRefunds.record(selected, id, value, why);
            return id;
        }, saved -> status.setText("Refund recorded: " + saved));
    }

    private <T> void run(Callable<T> task, Consumer<T> result) {
        reload.setEnabled(false);
        submit.setEnabled(false);
        status.setText("Working…");
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    result.accept(get());
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Action interrupted.");
                } catch (ExecutionException failure) {
                    status.setText("Refund unavailable. Check the credit amount, reference and database connection.");
                } finally {
                    reload.setEnabled(true);
                    submit.setEnabled(receipts.getItemCount() > 0);
                }
            }
        }.execute();
    }

    private static void addField(JPanel panel, String caption, JComponent input) {
        var label = new JLabel(caption);
        label.setLabelFor(input);
        panel.add(label);
        panel.add(input);
    }
}

package Hotel.Management.System;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TotalIncome extends JFrame {
    private final JTable table = Ui.table();
    private final JLabel status = Ui.muted(" ");
    private final JButton refresh = new JButton("Refresh");

    public TotalIncome() {
        super("Folio reconciliation");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        table.getAccessibleContext().setAccessibleName("Folio totals grouped by currency");
        var body = new JPanel(new BorderLayout(0, 8));
        var actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING));
        actions.add(refresh);
        body.add(Ui.scroll(table), BorderLayout.CENTER);
        body.add(actions, BorderLayout.NORTH);
        body.add(status, BorderLayout.SOUTH);
        refresh.addActionListener(event -> load());
        Ui.form(this, "Folio reconciliation", "Review posted totals by currency.", body, 1050, 500, false);
        load();
    }

    private void load() {
        refresh.setEnabled(false);
        status.setText("Loading posted totals…");
        new SwingWorker<DefaultTableModel, Void>() {
            @Override protected DefaultTableModel doInBackground() throws Exception {
                return loadTotals();
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    table.setModel(get());
                    status.setText("New folios only. Receipts and issued invoices are tracked separately.");
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Refresh interrupted.");
                } catch (ExecutionException failure) {
                    status.setText("Folio totals unavailable. Check the database connection and migrations.");
                } finally {
                    refresh.setEnabled(true);
                }
            }
        }.execute();
    }

    static DefaultTableModel loadTotals() throws java.sql.SQLException {
        Session.require(Accounts.Role.RECEPTION);
        String sql = """
                SELECT f.currency AS Currency,
                    SUM(f.deposits) AS Deposits,
                    SUM(f.payments) AS Payments,
                    SUM(f.refund_total) AS Refunds,
                    SUM(f.deposits + f.payments - f.refund_total) AS `Net receipts`,
                    SUM(COALESCE(f.invoice_total, 0)) AS `Issued invoices`,
                    SUM(CASE WHEN f.invoice_total IS NULL THEN GREATEST(f.balance, 0) ELSE 0 END)
                        AS Outstanding,
                    SUM(CASE WHEN f.invoice_total IS NULL THEN GREATEST(-f.balance, 0) ELSE 0 END)
                        AS `Credit balances`
                FROM (
                  SELECT p.currency, COALESCE(r.deposits, 0) AS deposits,
                      COALESCE(r.payments, 0) AS payments, COALESCE(x.refunds, 0) AS refund_total, i.total AS invoice_total,
                      GREATEST(1, DATEDIFF(?, p.first_night)) * p.nightly_rate
                        - COALESCE(r.deposits, 0) - COALESCE(r.payments, 0) + COALESCE(x.refunds, 0) AS balance
                  FROM stay_folio p
                  LEFT JOIN (
                    SELECT stay_number, SUM(CASE WHEN kind = 'DEPOSIT' THEN amount ELSE 0 END) AS deposits,
                        SUM(CASE WHEN kind = 'PAYMENT' THEN amount ELSE 0 END) AS payments
                    FROM folio_receipt GROUP BY stay_number
                  ) r ON r.stay_number = p.stay_number
                  LEFT JOIN (
                    SELECT r.stay_number, SUM(f.amount) AS refunds
                    FROM folio_refund f JOIN folio_receipt r USING (receipt_reference) GROUP BY r.stay_number
                  ) x ON x.stay_number = p.stay_number
                  LEFT JOIN stay_invoice i ON i.stay_number = p.stay_number
                ) f
                GROUP BY f.currency ORDER BY f.currency
                """;
        try (var db = Database.open(); var query = db.prepareStatement(sql)) {
            query.setObject(1, LocalDate.now());
            return ResultTables.read(query.executeQuery());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TotalIncome::new);
    }
}

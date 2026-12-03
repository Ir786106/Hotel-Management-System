package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

public class CheckOut extends JFrame {
    private final JComboBox<StayOperations.StayChoice> customers = new JComboBox<>();
    private final JButton refresh = new JButton("Reload stays");
    private final JButton check = new JButton("Load balance");
    private final JButton payment = new JButton("Record payment");
    private final JButton confirm = new JButton("Confirm checkout");
    private final JLabel status = new JLabel(" ");
    private final JLabel details = new JLabel(" ");
    private StayOperations.Balance loaded;

    public CheckOut() {
        super("Check Out");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel body = new JPanel(new GridLayout(0, 1, 8, 8));
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel label = new JLabel("Active customer");
        label.setLabelFor(customers);
        body.add(label);
        body.add(customers);
        body.add(refresh);
        body.add(check);
        body.add(details);
        body.add(payment);
        body.add(confirm);
        body.add(status);
        add(body, BorderLayout.CENTER);
        customers.addActionListener(event -> clearBalance());
        refresh.addActionListener(event -> loadCustomers());
        check.addActionListener(event -> loadBalance());
        payment.addActionListener(event -> recordPayment());
        confirm.addActionListener(event -> confirmCheckout());
        setSize(660, 410);
        setLocationRelativeTo(null);
        clearBalance();
        setVisible(true);
        loadCustomers();
    }

    private void loadCustomers() {
        clearBalance();
        run(StayOperations::activeStayChoices, (List<StayOperations.StayChoice> ids) -> {
            customers.setModel(new DefaultComboBoxModel<>(ids.toArray(StayOperations.StayChoice[]::new)));
            status.setText(ids.isEmpty() ? "No active stays." : "Load the balance before checkout.");
        });
    }

    private void loadBalance() {
        String id = selectedId();
        clearBalance();
        if (id == null) return;
        run(() -> StayOperations.balance(id), balance -> {
            showBalance(balance);
        });
    }

    private void confirmCheckout() {
        StayOperations.Balance balance = loaded;
        if (balance == null || balance.pending().signum() != 0
                || !balance.customerId().equals(selectedId())) return;
        int answer = JOptionPane.showConfirmDialog(this, "Check out room " + balance.room() + "?",
                "Confirm checkout", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;
        clearBalance();
        run(() -> {
            return StayOperations.checkout(balance);
        }, invoice -> {
            for (int index = 0; index < customers.getItemCount(); index++) {
                if (customers.getItemAt(index).id().equals(balance.customerId())) {
                    customers.removeItemAt(index);
                    break;
                }
            }
            status.setText("Checkout complete. Invoice #" + invoice + ". Room marked dirty.");
        });
    }

    private void showBalance(StayOperations.Balance balance) {
        loaded = balance;
        var folio = balance.folio();
        details.setText("Charges " + folio.charges().toPlainString() + " · Net receipts "
                + folio.receipts().toPlainString() + " · Balance " + balance.pending().toPlainString()
                + " " + folio.currency());
        status.setText(balance.pending().signum() < 0 ? "Credit balance requires reconciliation."
                : balance.pending().signum() == 0 ? "Folio settled." : "Record payment before checkout.");
    }

    private void recordPayment() {
        String stay = selectedId();
        if (stay == null || loaded == null || !stay.equals(loaded.customerId())) return;
        var reference = new JTextField();
        var amount = new JTextField(loaded.pending().toPlainString());
        var form = new JPanel(new GridLayout(0, 2));
        var refLabel = new JLabel("External receipt reference");
        refLabel.setLabelFor(reference);
        var amountLabel = new JLabel("Amount (" + loaded.folio().currency() + ")");
        amountLabel.setLabelFor(amount);
        form.add(refLabel);
        form.add(reference);
        form.add(amountLabel);
        form.add(amount);
        if (JOptionPane.showConfirmDialog(this, form, "Record received payment", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        String paymentReference = reference.getText().strip();
        String money = amount.getText().strip();
        clearBalance();
        run(() -> {
            StayOperations.recordPayment(stay, paymentReference, money);
            return StayOperations.balance(stay);
        }, balance -> {
            showBalance(balance);
            status.setText("Receipt recorded: " + paymentReference);
        });
    }

    private String selectedId() {
        var stay = (StayOperations.StayChoice) customers.getSelectedItem();
        return stay == null ? null : stay.id();
    }

    private void clearBalance() {
        loaded = null;
        details.setText(" ");
        confirm.setEnabled(false);
        payment.setEnabled(false);
    }

    private <T> void run(Callable<T> action, Consumer<T> success) {
        status.setText("Working…");
        setBusy(true);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception {
                return action.call();
            }
            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    success.accept(get());
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Action interrupted. Reload to retry.");
                } catch (ExecutionException failure) {
                    status.setText("Action unavailable. Check the connection and reload the stay.");
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        customers.setEnabled(!busy);
        refresh.setEnabled(!busy);
        check.setEnabled(!busy && customers.getSelectedItem() != null);
        payment.setEnabled(!busy && loaded != null && loaded.pending().signum() > 0);
        confirm.setEnabled(!busy && loaded != null && loaded.pending().signum() == 0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CheckOut::new);
    }
}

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
        body.add(confirm);
        body.add(status);
        add(body, BorderLayout.CENTER);
        customers.addActionListener(event -> clearBalance());
        refresh.addActionListener(event -> loadCustomers());
        check.addActionListener(event -> loadBalance());
        confirm.addActionListener(event -> confirmCheckout());
        setSize(580, 350);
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
            loaded = balance;
            details.setText("Room " + balance.room() + "   ·   Estimated balance " + balance.pending().toPlainString());
            status.setText(balance.pending().signum() > 0 ? "Settle the outstanding amount before checkout." : "Balance loaded.");
        });
    }

    private void confirmCheckout() {
        StayOperations.Balance balance = loaded;
        if (balance == null || balance.pending().signum() > 0
                || !balance.customerId().equals(selectedId())) return;
        int answer = JOptionPane.showConfirmDialog(this, "Check out room " + balance.room() + "?",
                "Confirm checkout", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;
        clearBalance();
        run(() -> {
            StayOperations.checkout(balance);
            return balance.customerId();
        }, id -> {
            for (int index = 0; index < customers.getItemCount(); index++) {
                if (customers.getItemAt(index).id().equals(id)) {
                    customers.removeItemAt(index);
                    break;
                }
            }
            status.setText("Checkout complete. Room marked dirty.");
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
        confirm.setEnabled(!busy && loaded != null && loaded.pending().signum() <= 0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CheckOut::new);
    }
}

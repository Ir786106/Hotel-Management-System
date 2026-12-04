package Hotel.Management.System;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

final class Ui {
    private Ui() {}

    static void primary(JButton button) {
        button.putClientProperty("FlatLaf.style",
                "background: #1d4ed8; foreground: #ffffff; hoverBackground: #1e40af; pressedBackground: #1e3a8a; borderColor: #1d4ed8");
    }

    static JLabel heading(String text) {
        return new JLabel(text) {
            @Override public void updateUI() {
                super.updateUI();
                setFont(UIManager.getFont("Label.font").deriveFont(Font.BOLD, 26f));
            }
        };
    }

    static JLabel muted(String text) {
        return new JLabel(text) {
            @Override public void updateUI() {
                super.updateUI();
                setForeground(UIManager.getColor("Hotel.muted"));
            }
        };
    }

    static JPanel surface(LayoutManager layout) {
        return new JPanel(layout) {
            @Override public void updateUI() {
                super.updateUI();
                setBackground(UIManager.getColor("Hotel.surface"));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIManager.getColor("Hotel.border"), 1, true),
                        new EmptyBorder(16, 18, 16, 18)));
            }
        };
    }

    static JScrollPane scroll(Component content) {
        var scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    static JTable table() {
        var table = new JTable();
        table.setFillsViewportHeight(true);
        table.setRowHeight(38);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    @FunctionalInterface interface Rows {
        DefaultTableModel load() throws Exception;
    }

    static <T> void work(JFrame owner, java.util.concurrent.Callable<T> action,
                         java.util.function.Consumer<T> success, Runnable failure, Runnable finish) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return action.call(); }
            @Override protected void done() {
                if (!owner.isDisplayable()) return;
                try {
                    success.accept(get());
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    failure.run();
                } catch (java.util.concurrent.ExecutionException unavailable) {
                    failure.run();
                } finally {
                    finish.run();
                }
            }
        }.execute();
    }

    static JFrame directory(JFrame frame, String title, String detail, Rows rows) {
        AppTheme.initialize();
        var table = table();
        var filter = new JTextField(18);
        var refresh = new JButton("Refresh");
        var status = muted(" ");
        var toolbar = new JPanel(new FlowLayout(FlowLayout.LEADING, GAP, 4));
        var searchLabel = new JLabel("Filter rows");
        searchLabel.setLabelFor(filter);
        toolbar.add(searchLabel);
        toolbar.add(filter);
        toolbar.add(refresh);
        filter.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void apply() {
                if (table.getRowSorter() instanceof javax.swing.table.TableRowSorter<?> sorter) {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(filter.getText())));
                }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent event) { apply(); }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { apply(); }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { apply(); }
        });
        refresh.addActionListener(event -> {
            refresh.setEnabled(false);
            status.setText("Loading records…");
            new SwingWorker<DefaultTableModel, Void>() {
                protected DefaultTableModel doInBackground() throws Exception { return rows.load(); }
                protected void done() {
                    if (!frame.isDisplayable()) return;
                    try {
                        var model = get();
                        table.setModel(model);
                        filter.setText("");
                        status.setText(model.getRowCount() == 0 ? "No records to show." : model.getRowCount() + " records loaded");
                    } catch (InterruptedException failure) {
                        Thread.currentThread().interrupt();
                        status.setText("Loading interrupted. Select Refresh to retry.");
                    } catch (java.util.concurrent.ExecutionException failure) {
                        table.setModel(new DefaultTableModel());
                        status.setText("Records unavailable. Check the database connection and retry.");
                    } finally {
                        refresh.setEnabled(true);
                    }
                }
            }.execute();
        });
        var body = new JPanel(new BorderLayout(0, GAP));
        body.add(toolbar, BorderLayout.NORTH);
        body.add(scroll(table), BorderLayout.CENTER);
        body.add(status, BorderLayout.SOUTH);
        form(frame, title, detail, body, 900, 560, false);
        frame.getRootPane().registerKeyboardAction(event -> filter.requestFocusInWindow(),
                KeyStroke.getKeyStroke("control F"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        refresh.doClick(0);
        return frame;
    }

    static void form(JFrame frame, String title, String detail, JComponent body,
                     int width, int height, boolean scroll) {
        AppTheme.initialize();
        frame.setTitle(title);
        Branding.apply(frame);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        var page = new JPanel(new BorderLayout(0, GAP));
        page.setBorder(new EmptyBorder(INSET, INSET, INSET, INSET));
        var header = new JPanel(new BorderLayout(0, 5));
        header.setOpaque(false);
        header.add(heading(title), BorderLayout.NORTH);
        header.add(muted(detail), BorderLayout.CENTER);
        page.add(header, BorderLayout.NORTH);
        page.add(scroll ? scroll(body) : body, BorderLayout.CENTER);
        frame.setContentPane(page);
        frame.getRootPane().registerKeyboardAction(event -> frame.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        var desktop = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setMinimumSize(new Dimension(Math.min(520, desktop.width), Math.min(350, desktop.height)));
        frame.setSize(Math.min(width, desktop.width), Math.min(height, desktop.height));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static final int GAP = AppTheme.GAP;
    static final int INSET = AppTheme.INSET;

    static final class Fields extends JPanel {
        private int row;
        Fields() {
            super(new GridBagLayout());
            setBorder(new EmptyBorder(12, 12, 12, 12));
        }
        void addRow(String caption, JComponent field) {
            var label = new JLabel(caption);
            label.setLabelFor(field);
            var placement = new GridBagConstraints();
            placement.gridy = row++;
            placement.anchor = GridBagConstraints.LINE_START;
            placement.insets = new Insets(5, 6, 5, 6);
            add(label, placement);
            placement.gridx = 1;
            placement.weightx = 1;
            placement.fill = GridBagConstraints.HORIZONTAL;
            add(field, placement);
        }
        void actions(JButton... buttons) {
            var group = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
            for (var button : buttons) group.add(button);
            var placement = new GridBagConstraints();
            placement.gridy = row++;
            placement.gridx = 1;
            placement.anchor = GridBagConstraints.LINE_START;
            placement.insets = new Insets(12, 0, 0, 0);
            add(group, placement);
            placement.gridy = row;
            placement.weighty = 1;
            add(Box.createVerticalGlue(), placement);
        }
    }
}

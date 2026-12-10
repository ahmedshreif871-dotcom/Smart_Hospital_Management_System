package billing.gui;

import billing.model.Invoice;
import billing.model.Payment;
import billing.service.BillingService;
import billing.service.PaymentMethod;
import billing.util.Helpers;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;


public class BillingPanel extends JPanel {
    private final BillingService service;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Invoice ID", "Patient", "Date", "Subtotal", "Discount", "Total", "Paid", "Balance", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = UiStyle.field(20);
    private final JLabel selectedInfo = new JLabel("Select an invoice to view its details.");
    private final JLabel summary = new JLabel(" ");
    private final JPanel tableArea = new JPanel(new BorderLayout());
    private final JLabel emptyState = new JLabel("No invoices found. Create a new invoice to get started.", JLabel.CENTER);
    private JButton addItemButton;
    private JButton discountButton;
    private JButton paymentButton;
    private JButton historyButton;

    // Ahmed add this to add panel in Main frame
    public BillingPanel() {
        this(new BillingService(
                new billing.repository.FileInvoiceRepository(java.nio.file.Paths.get("data", "invoices.txt")),
                billing.util.ActivityLog.getInstance()
        ));
    }

    public BillingPanel(BillingService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiStyle.BG);
        setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Billing Management");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(UiStyle.TEXT);
        JLabel subtitle = new JLabel("Create invoices, manage payments and track outstanding balances");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(UiStyle.MUTED);
        JPanel headings = new JPanel(new GridLayout(2, 1, 0, 5));
        headings.setOpaque(false);
        headings.add(title);
        headings.add(subtitle);
        top.add(headings, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        searchField.setToolTipText("Search by invoice ID, patient ID or patient name");
        JButton search = UiStyle.button("Search", UiStyle.NAVY);
        JButton clear = UiStyle.button("Show All", new Color(105, 119, 140));
        JButton create = UiStyle.button("+ New Invoice", UiStyle.BLUE);
        toolbar.add(new JLabel("Search")); toolbar.add(searchField); toolbar.add(search); toolbar.add(clear);
        toolbar.add(javax.swing.Box.createHorizontalStrut(20)); toolbar.add(create);
        center.add(toolbar, BorderLayout.NORTH);

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(235, 240, 248));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(8).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(105);
        table.getColumnModel().getColumn(1).setPreferredWidth(175);
        table.getColumnModel().getColumn(8).setPreferredWidth(105);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 239)));
        tableArea.setOpaque(false);
        emptyState.setFont(new Font("Arial", Font.PLAIN, 13));
        emptyState.setForeground(UiStyle.MUTED);
        emptyState.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 239)));
        tableArea.add(scroll, BorderLayout.CENTER);
        center.add(tableArea, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        addItemButton = UiStyle.button("Add Service / Medicine", new Color(74, 126, 168));
        discountButton = UiStyle.button("Apply Discount", UiStyle.ORANGE);
        paymentButton = UiStyle.button("Record Payment", UiStyle.GREEN);
        historyButton = UiStyle.button("Payment History", UiStyle.NAVY);
        actions.add(addItemButton); actions.add(discountButton); actions.add(paymentButton); actions.add(historyButton);
        setInvoiceActionsEnabled(false);
        selectedInfo.setForeground(UiStyle.MUTED);
        selectedInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        bottom.add(selectedInfo, BorderLayout.NORTH);
        bottom.add(actions, BorderLayout.CENTER);
        summary.setForeground(UiStyle.TEXT);
        summary.setFont(new Font("Arial", Font.BOLD, 12));
        bottom.add(summary, BorderLayout.SOUTH);
        center.add(bottom, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        search.addActionListener(e -> refreshTable(service.search(searchField.getText())));
        searchField.addActionListener(e -> refreshTable(service.search(searchField.getText())));
        clear.addActionListener(e -> { searchField.setText(""); refresh(); });
        create.addActionListener(e -> createInvoice());
        addItemButton.addActionListener(e -> addItem());
        discountButton.addActionListener(e -> applyDiscount());
        paymentButton.addActionListener(e -> recordPayment());
        historyButton.addActionListener(e -> paymentHistory());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedInfo();
                setInvoiceActionsEnabled(table.getSelectedRow() >= 0);
            }
        });
        refresh();
    }

    public void refresh() { refreshTable(service.search("")); }

    private void refreshTable(List<Invoice> invoices) {
        tableModel.setRowCount(0);
        for (Invoice inv : invoices) {
            tableModel.addRow(new Object[]{inv.getId(), inv.getPatientName() + " (" + inv.getPatientId() + ")",
                inv.getDate(), Helpers.formatMoney(inv.getSubtotal()), Helpers.formatMoney(inv.getDiscountAmount()),
                Helpers.formatMoney(inv.getTotal()), Helpers.formatMoney(inv.getPaid()),
                Helpers.formatMoney(inv.getRemaining()), inv.getStatus().getLabel()});
        }
        if (tableModel.getRowCount() == 0) {
            tableArea.removeAll();
            tableArea.add(emptyState, BorderLayout.CENTER);
        } else {
            tableArea.removeAll();
            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 239)));
            tableArea.add(scroll, BorderLayout.CENTER);
        }
        tableArea.revalidate();
        tableArea.repaint();
        if (table.getSelectedRow() < 0) setInvoiceActionsEnabled(false);
        summary.setText("Invoices: " + service.getAllInvoices().size() + "     |     Collected: "
                + Helpers.formatMoney(service.getTotalCollected()) + "     |     Outstanding: "
                + Helpers.formatMoney(service.getTotalOutstanding()));
        updateSelectedInfo();
    }

    private void setInvoiceActionsEnabled(boolean enabled) {
        if (addItemButton != null) addItemButton.setEnabled(enabled);
        if (discountButton != null) discountButton.setEnabled(enabled);
        if (paymentButton != null) paymentButton.setEnabled(enabled);
        if (historyButton != null) historyButton.setEnabled(enabled);
    }

    private Invoice selectedInvoice() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select an invoice first."); return null; }
        return service.findById(String.valueOf(table.getValueAt(row, 0)));
    }

    private void updateSelectedInfo() {
        Invoice inv = null;
        int row = table.getSelectedRow();
        if (row >= 0) inv = service.findById(String.valueOf(table.getValueAt(row, 0)));
        selectedInfo.setText(inv == null ? "Select an invoice to view its details."
                : "Selected: " + inv.getId() + "  |  " + inv.getPatientName() + "  |  " + inv.getStatus().getLabel());
        setInvoiceActionsEnabled(inv != null);
    }

    private void createInvoice() {
        JTextField id = UiStyle.field(16), name = UiStyle.field(16), fee = UiStyle.field(16);
        JPanel form = formPanel(new String[]{"Patient ID", "Patient Name", "Consultation Fee (EGP)"}, new JTextField[]{id, name, fee});
        if (JOptionPane.showConfirmDialog(this, form, "Create New Invoice", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Double amount = Helpers.parseAmount(fee.getText());
        if (amount == null) { error("Enter a valid consultation fee."); return; }
        String result = service.createInvoice(id.getText(), name.getText(), amount);
        if (result != null) error(result); else { success("Invoice created successfully."); refresh(); }
    }

    private void addItem() {
        Invoice inv = selectedInvoice(); if (inv == null) return;
        JTextField desc = UiStyle.field(16), qty = UiStyle.field(8), price = UiStyle.field(10);
        JPanel form = formPanel(new String[]{"Service / Medicine", "Quantity", "Unit Price (EGP)"}, new JTextField[]{desc, qty, price});
        if (JOptionPane.showConfirmDialog(this, form, "Add Invoice Item", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Integer q = Helpers.parseInt(qty.getText()); Double p = Helpers.parseAmount(price.getText());
        if (q == null || p == null) { error("Enter a whole quantity and a valid unit price."); return; }
        String result = service.addItem(inv.getId(), desc.getText(), q, p);
        if (result != null) error(result); else { success("Item added."); refresh(); }
    }

    private void applyDiscount() {
        Invoice inv = selectedInvoice(); if (inv == null) return;
        JTextField percent = UiStyle.field(10), fixed = UiStyle.field(10);
        percent.setText(String.valueOf(inv.getDiscountPercent())); fixed.setText(String.valueOf(inv.getDiscountFixed()));
        JPanel form = formPanel(new String[]{"Discount Percentage (0-100)", "Fixed Discount (EGP)"}, new JTextField[]{percent, fixed});
        if (JOptionPane.showConfirmDialog(this, form, "Apply Discount", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Double pc = Helpers.parseAmount(percent.getText()), fx = Helpers.parseAmount(fixed.getText());
        if (pc == null || fx == null) { error("Enter valid discount values."); return; }
        String result = service.applyDiscount(inv.getId(), pc, fx);
        if (result != null) error(result); else { success("Discount updated."); refresh(); }
    }

    private void recordPayment() {
        Invoice inv = selectedInvoice(); if (inv == null) return;
        JTextField amount = UiStyle.field(12);
        JComboBox<String> method = new JComboBox<>(new String[]{"Cash", "Card"});
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 10));
        form.add(new JLabel("Amount (EGP)")); form.add(amount); form.add(new JLabel("Payment Method")); form.add(method);
        if (JOptionPane.showConfirmDialog(this, form, "Record Payment | Balance: " + Helpers.formatMoney(inv.getRemaining()), JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Double value = Helpers.parseAmount(amount.getText());
        if (value == null) { error("Enter a valid payment amount."); return; }
        PaymentMethod pm = "Cash".equals(method.getSelectedItem()) ? new PaymentMethod.CashFactory().create() : new PaymentMethod.CardFactory().create();
        String result = service.pay(inv.getId(), value, pm);
        if (result != null) error(result); else { success("Payment saved successfully."); refresh(); }
    }

    private void paymentHistory() {
        Invoice inv = selectedInvoice(); if (inv == null) return;
        StringBuilder text = new StringBuilder("Invoice: ").append(inv.getId()).append("\n\n");
        if (inv.getPayments().isEmpty()) text.append("No payments recorded yet.");
        for (Payment p : inv.getPayments()) text.append(p.getTime()).append("   |   ").append(p.getMethod())
                .append("   |   ").append(Helpers.formatMoney(p.getAmount())).append('\n');
        text.append("\nTotal paid: ").append(Helpers.formatMoney(inv.getPaid()))
                .append("\nRemaining: ").append(Helpers.formatMoney(inv.getRemaining()));
        JOptionPane.showMessageDialog(this, text.toString(), "Payment History", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel formPanel(String[] labels, JTextField[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 10, 10));
        for (int i = 0; i < labels.length; i++) { panel.add(new JLabel(labels[i])); panel.add(fields[i]); }
        return panel;
    }
    private void error(String message) { JOptionPane.showMessageDialog(this, message, "Billing", JOptionPane.ERROR_MESSAGE); }
    private void success(String message) { JOptionPane.showMessageDialog(this, message, "Billing", JOptionPane.INFORMATION_MESSAGE); }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 11));
            if (!selected) {
                String status = value == null ? "" : value.toString();
                if ("PAID".equalsIgnoreCase(status)) {
                    label.setForeground(UiStyle.GREEN);
                    label.setBackground(new Color(232, 246, 240));
                } else if ("PARTIALLY PAID".equalsIgnoreCase(status)
                        || "PARTIALLY_PAID".equalsIgnoreCase(status)) {
                    label.setForeground(UiStyle.ORANGE);
                    label.setBackground(new Color(252, 244, 229));
                } else {
                    label.setForeground(UiStyle.RED);
                    label.setBackground(new Color(250, 237, 237));
                }
            } else {
                label.setForeground(table.getSelectionForeground());
                label.setBackground(table.getSelectionBackground());
            }
            return label;
        }
    }
}

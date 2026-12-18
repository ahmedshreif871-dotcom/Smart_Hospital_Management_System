package pharmacy.gui;

import pharmacy.DispensingService;
import pharmacy.FullOnlyPolicy;
import pharmacy.PartialPolicy;
import prescriptions.Prescription;
import prescriptions.PrescriptionItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Pharmacist's screen: pending prescriptions, stock check, dispense or reject. */
public class DispensePanel extends JPanel {
    private static final Color NAVY = new Color(20, 42, 68);
    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private final DispensingService service;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Prescription", "Patient", "Doctor", "Date", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea details = new JTextArea();
    private final JComboBox<String> policyBox =
            new JComboBox<>(new String[]{"Allow partial dispensing", "Full quantity only"});
    private List<Prescription> shown = new ArrayList<>();

    public DispensePanel(DispensingService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Pending prescriptions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        policyBox.setFont(FONT);
        policyBox.addActionListener(e -> service.setPolicy(
                policyBox.getSelectedIndex() == 0 ? new PartialPolicy() : new FullOnlyPolicy()));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(policyBox, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails();
        });
        details.setEditable(false);
        details.setFont(FONT);
        JScrollPane detailsScroll = new JScrollPane(details);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Medicines and current stock"));
        detailsScroll.setPreferredSize(new Dimension(0, 190));
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(detailsScroll, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JButton refresh = button("Refresh", NAVY);
        refresh.addActionListener(e -> refresh());
        JButton reject = button("Reject", new Color(180, 50, 50));
        reject.addActionListener(e -> reject());
        JButton dispense = button("Dispense", new Color(39, 150, 90));
        dispense.addActionListener(e -> dispense());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(refresh);
        buttons.add(reject);
        buttons.add(dispense);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            shown = service.pending();
        } catch (IllegalStateException e) {
            shown = new ArrayList<>();
            JOptionPane.showMessageDialog(this, "Cannot read the prescriptions: " + e.getMessage(),
                    "Cannot continue", JOptionPane.WARNING_MESSAGE);
        }
        for (Prescription p : shown)
            model.addRow(new Object[]{p.getId(), p.getPatientId(), p.getDoctorId(), p.getDate(), p.getStatus()});
        details.setText(shown.isEmpty() ? "No pending prescriptions." : "Select a prescription to see its medicines.");
    }

    private Prescription selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : shown.get(row);
    }

    private void showDetails() {
        Prescription p = selected();
        if (p == null) return;
        StringBuilder sb = new StringBuilder();
        for (PrescriptionItem i : p.getItems()) {
            int stock = service.stockOf(i.getMedicineId());
            sb.append(i.getMedicineName()).append("  ").append(i.getDosage()).append(", ").append(i.getFrequency())
              .append(", ").append(i.getDurationDays()).append(" days\n")
              .append("   dispensed ").append(i.getDispensedQuantity()).append(" of ").append(i.getQuantity())
              .append("   |   in stock: ").append(stock < 0 ? "not found" : String.valueOf(stock));
            if (!i.getInstructions().isBlank()) sb.append("\n   instructions: ").append(i.getInstructions());
            sb.append("\n\n");
        }
        details.setText(sb.toString());
    }

    private void dispense() {
        Prescription p = selected();
        if (p == null) {
            message("Select a prescription first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String result = service.dispense(p.getId());
        if (result.equals("OK")) message("Prescription dispensed.", JOptionPane.INFORMATION_MESSAGE);
        else if (result.startsWith("Partially")) message(result, JOptionPane.INFORMATION_MESSAGE);
        else message(result, JOptionPane.WARNING_MESSAGE);
        refresh();
    }

    private void reject() {
        Prescription p = selected();
        if (p == null) {
            message("Select a prescription first.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Reject prescription " + p.getId() + "?",
                "Reject", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        String result = service.reject(p.getId());
        if (result.equals("OK")) message("Prescription rejected.", JOptionPane.INFORMATION_MESSAGE);
        else message(result, JOptionPane.WARNING_MESSAGE);
        refresh();
    }

    private void message(String text, int type) {
        JOptionPane.showMessageDialog(this, text, "Pharmacy", type);
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }
}

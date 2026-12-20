package reports;

import appointment.model.Appointment;
import appointment.model.AppointmentStatus;
import appointment.service.AppointmentService;
import billing.gui.UiStyle;
import billing.model.Invoice;
import billing.service.BillingService;
import billing.util.Helpers;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pharmacy.Medicine;

/** Reports screen: billing totals, unpaid invoices, appointments by status and low-stock medicines. */
public class ReportsPanel extends JPanel {

    private final BillingService billing;
    private final AppointmentService appointments;
    private final Supplier<List<Medicine>> medicines;

    private final JLabel billedValue = valueLabel();
    private final JLabel collectedValue = valueLabel();
    private final JLabel outstandingValue = valueLabel();
    private final JLabel lowStockValue = valueLabel();

    private final DefaultTableModel unpaidModel = model("Invoice ID", "Patient", "Total", "Paid", "Balance", "Status");
    private final DefaultTableModel statusModel = model("Appointment Status", "Count");

    public ReportsPanel(BillingService billing, AppointmentService appointments, Supplier<List<Medicine>> medicines) {
        this.billing = billing;
        this.appointments = appointments;
        this.medicines = medicines;

        setLayout(new BorderLayout(0, 14));
        setBackground(UiStyle.BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiStyle.CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        JLabel title = new JLabel("Reports");
        title.setFont(new Font("Segoe UI Black", Font.BOLD, 20));
        title.setForeground(UiStyle.NAVY);
        topBar.add(title, BorderLayout.WEST);
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        topRight.setOpaque(false);
        JButton refreshBtn = UiStyle.button("Refresh", UiStyle.TEAL);
        refreshBtn.addActionListener(e -> refresh());
        topRight.add(refreshBtn);
        topBar.add(topRight, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(4, 24, 20, 24));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(card("Total Billed", billedValue));
        cards.add(card("Collected", collectedValue));
        cards.add(card("Outstanding", outstandingValue));
        cards.add(card("Low / Out of Stock", lowStockValue));
        body.add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setOpaque(false);
        tables.add(tableCard("Unpaid Invoices", unpaidModel));
        tables.add(tableCard("Appointments by Status", statusModel));
        body.add(tables, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        billedValue.setText(Helpers.formatMoney(billing.getTotalBilled()));
        collectedValue.setText(Helpers.formatMoney(billing.getTotalCollected()));
        outstandingValue.setText(Helpers.formatMoney(billing.getTotalOutstanding()));

        int low = 0;
        for (Medicine m : medicines.get()) {
            if (!"In Stock".equals(m.getStorageCase())) low++;
        }
        lowStockValue.setText(String.valueOf(low));

        unpaidModel.setRowCount(0);
        for (Invoice inv : billing.getOpenInvoices()) {
            unpaidModel.addRow(new Object[]{
                inv.getId(),
                inv.getPatientName() + " (" + inv.getPatientId() + ")",
                Helpers.formatMoney(inv.getTotal()),
                Helpers.formatMoney(inv.getPaid()),
                Helpers.formatMoney(inv.getRemaining()),
                inv.getStatus().getLabel()
            });
        }
        if (unpaidModel.getRowCount() == 0) {
            unpaidModel.addRow(new Object[]{"No unpaid invoices", "", "", "", "", ""});
        }

        int[] counts = new int[AppointmentStatus.values().length];
        for (Appointment a : appointments.getAllAppointments()) counts[a.getStatus().ordinal()]++;
        statusModel.setRowCount(0);
        for (AppointmentStatus s : AppointmentStatus.values()) {
            statusModel.addRow(new Object[]{s.name(), counts[s.ordinal()]});
        }
    }

    // ---------------------------------------------------------------- small UI helpers

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("-");
        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setForeground(UiStyle.NAVY);
        return l;
    }

    private static JPanel card(String caption, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(UiStyle.CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel c = new JLabel(caption);
        c.setFont(new Font("Segoe UI", Font.BOLD, 12));
        c.setForeground(UiStyle.MUTED);
        p.add(c, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private static JPanel tableCard(String heading, DefaultTableModel model) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(UiStyle.CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JLabel h = new JLabel(heading);
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
        h.setForeground(UiStyle.NAVY);
        p.add(h, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(UiStyle.TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 30));
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(226, 232, 240));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scroll.getViewport().setBackground(Color.WHITE);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }
}

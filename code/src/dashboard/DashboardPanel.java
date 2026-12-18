package dashboard;

import appointment.model.Appointment;
import billing.util.ActivityLog;
import hospital.AppointmentLinks;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;


public class DashboardPanel extends JPanel {
    private static final Color NAVY = new Color(0, 0, 153);
    private static final Color TEAL = new Color(0, 115, 115);
    private static final Color ORANGE = new Color(214, 115, 0);
    private static final Color GREEN = new Color(0, 153, 51);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color BLUE = new Color(25, 95, 190);
    private static final Color BG = new Color(240, 242, 245);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(226, 232, 240);

    private final DashboardService service;

    private final JLabel dateLabel = new JLabel();
    private final JLabel appointmentsCard = valueLabel();
    private final JLabel patientsCard = valueLabel();
    private final JLabel completedCard = valueLabel();
    private final JLabel waitingCard = valueLabel();
    private final JLabel consultationCard = valueLabel();
    private final JLabel revenueCard = valueLabel();
    private final JLabel lowStockCard = valueLabel();
    private final JLabel cancelledCard = valueLabel();

    private final DefaultTableModel scheduleModel = new DefaultTableModel(
            new Object[]{"Time", "Patient", "Doctor", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable scheduleTable = new JTable(scheduleModel);
    private final DefaultTableModel activityModel = new DefaultTableModel(
            new Object[]{"Time", "Type", "Activity"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable activityTable = new JTable(activityModel);
    private final WeekChart weekChart = new WeekChart();

    public DashboardPanel(DashboardService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(BG);

        add(buildTopBar(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 16));
        body.add(buildCards(), BorderLayout.NORTH);
        body.add(buildLower(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // Observer: kol ma yeb2a fe 7adas gedid (daf3a, invoice...) el arqam tet8ayar
        ActivityLog.getInstance().addListener(() -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));

        JLabel title = new JLabel("Overview Dashboard");
        title.setFont(new Font("Segoe UI Black", Font.BOLD, 20));
        title.setForeground(NAVY);
        topBar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLabel.setForeground(MUTED);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setBackground(TEAL);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setOpaque(true);
        refreshBtn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        refreshBtn.addActionListener(e -> refresh());
        right.add(dateLabel);
        right.add(refreshBtn);
        topBar.add(right, BorderLayout.EAST);
        return topBar;
    }

    private JPanel buildCards() {
        JPanel grid = new JPanel(new GridLayout(2, 4, 12, 12));
        grid.setOpaque(false);
        grid.add(card("Appointments Today", appointmentsCard, NAVY));
        grid.add(card("Patients Today", patientsCard, BLUE));
        grid.add(card("Completed", completedCard, GREEN));
        grid.add(card("Cancelled", cancelledCard, RED));
        grid.add(card("Waiting in Queue", waitingCard, ORANGE));
        grid.add(card("In Consultation", consultationCard, TEAL));
        grid.add(card("Revenue Today", revenueCard, GREEN));
        grid.add(card("Low / Out of Stock", lowStockCard, RED));
        grid.setPreferredSize(new Dimension(0, 160));
        return grid;
    }

    private JPanel buildLower() {
        JPanel lower = new JPanel(new GridLayout(1, 2, 12, 0));
        lower.setOpaque(false);

        // left: today's schedule + week chart
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 12));
        left.setOpaque(false);
        left.add(titled("Today's Schedule", new JScrollPane(styleTable(scheduleTable))));
        left.add(titled("Appointments This Week", weekChart));

        // right: recent activity
        lower.add(left);
        lower.add(titled("Recent Activity", new JScrollPane(styleTable(activityTable))));
        return lower;
    }

    // bn7seb el arqam men el service w nrasemha fel cards wel gadawel
    public void refresh() {
        DashboardService.Stats s = service.getStats();
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy")));
        appointmentsCard.setText(String.valueOf(s.appointmentsToday));
        patientsCard.setText(String.valueOf(s.patientsToday));
        completedCard.setText(String.valueOf(s.completedToday));
        cancelledCard.setText(String.valueOf(s.cancelledToday));
        waitingCard.setText(String.valueOf(s.waiting + s.called));
        consultationCard.setText(String.valueOf(s.inConsultation));
        revenueCard.setText(String.format("%.2f EGP", s.revenueToday));
        lowStockCard.setText(String.valueOf(s.lowStockCount));

        scheduleModel.setRowCount(0);
        List<Appointment> schedule = service.getTodaysSchedule();
        for (Appointment a : schedule) {
            scheduleModel.addRow(new Object[]{
                    a.getSlot().start() + " - " + a.getSlot().end(),
                    AppointmentLinks.patientName(a.getPatientId()), AppointmentLinks.doctorName(a.getDoctorId()), a.getStatus()});
        }

        activityModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        for (ActivityLog.Activity act : s.recent) {
            activityModel.addRow(new Object[]{act.time.format(fmt), act.type, act.message});
        }

        weekChart.setCounts(service.getWeekCounts());
    }

    // ---------- small UI helpers ----------
    private static JLabel valueLabel() {
        JLabel l = new JLabel("0");
        l.setFont(new Font("Segoe UI", Font.BOLD, 24));
        l.setForeground(TEXT);
        return l;
    }

    private static JPanel card(String caption, JLabel value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14))));
        JLabel c = new JLabel(caption);
        c.setFont(new Font("Segoe UI", Font.BOLD, 12));
        c.setForeground(MUTED);
        p.add(c, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private static JPanel titled(String title, JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createLineBorder(BORDER));
        JLabel l = new JLabel(title);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(NAVY);
        l.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        p.add(l, BorderLayout.NORTH);
        if (content instanceof JScrollPane sp) sp.setBorder(BorderFactory.createEmptyBorder());
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private static JTable styleTable(JTable t) {
        t.setRowHeight(24);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Simple bar chart (Mon..Sun) drawn with Graphics2D, no extra library needed. */
    private static class WeekChart extends JComponent {
        private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        private int[] counts = new int[7];

        void setCounts(int[] c) { this.counts = c; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int left = 20, right = 20, top = 14, bottom = 26;
            int max = 1;
            for (int c : counts) max = Math.max(max, c);
            int slot = (w - left - right) / 7;
            int barW = Math.max(12, slot - 22);
            int chartH = h - top - bottom;
            int todayIdx = LocalDate.now().getDayOfWeek().getValue() - 1;
            FontMetrics fm;
            g.setStroke(new BasicStroke(1f));
            g.setColor(BORDER);
            g.drawLine(left, h - bottom, w - right, h - bottom);
            for (int i = 0; i < 7; i++) {
                int bh = (int) Math.round((double) counts[i] / max * (chartH - 14));
                int x = left + i * slot + (slot - barW) / 2;
                int y = h - bottom - bh;
                g.setColor(i == todayIdx ? NAVY : new Color(147, 170, 214));
                g.fillRoundRect(x, y, barW, bh, 6, 6);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                fm = g.getFontMetrics();
                g.setColor(TEXT);
                String n = String.valueOf(counts[i]);
                g.drawString(n, x + (barW - fm.stringWidth(n)) / 2, y - 3);
                g.setColor(MUTED);
                g.drawString(DAYS[i], x + (barW - fm.stringWidth(DAYS[i])) / 2, h - 9);
            }
            g.dispose();
        }
    }
}

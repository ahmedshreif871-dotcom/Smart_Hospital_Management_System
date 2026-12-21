import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

import appointment.gui.AppointmentPanel;
import appointment.gui.QueuePanel;
import billing.gui.BillingPanel;
import consultations.*;
import consultations.gui.ConsultationPanel;
import dashboard.DashboardPanel;
import dashboard.DashboardService;
import doctors.gui.DoctorsPanel;
import hospital.AppointmentLinks;
import hospital.HospitalData;
import patients.gui.PatientPanel;
import pharmacy.DispensingService;
import pharmacy.Medicine;
import pharmacy.PartialPolicy;
import pharmacy.files.MedicineHandle;
import pharmacy.gui.DispensePanel;
import pharmacy.gui.PharmacyStorage;
import prescriptions.PrescriptionRepository;
import reports.ReportsPanel;
import java.util.Set;
import users.HospitalUser;

public class MainFrame extends JFrame {

    public static final String OVERVIEW = "OVERVIEW";
    public static final String PATIENTS = "PATIENTS";
    public static final String DOCTORS = "DOCTORS";
    public static final String APPOINTMENTS = "APPOINTMENTS";
    public static final String QUEUE = "QUEUE";
    public static final String CONSULTATIONS = "CONSULTATIONS";
    public static final String PHARMACY = "PHARMACY";
    public static final String DISPENSE = "DISPENSE";
    public static final String BILLING = "BILLING";
    public static final String REPORTS = "REPORTS";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // create variable here
    private final DashboardPanel dashboardPanel;
    private final AppointmentPanel appointmentPanel;
    private final PatientPanel patientPanel;
    private final DoctorsPanel doctorsPanel;
    private final QueuePanel queuePanel;
    private final ConsultationPanel consultationPanel;
    private final PharmacyStorage pharmacypanel;
    private final DispensePanel dispensePanel;
    private final BillingPanel billingPanel;
    private final ReportsPanel reportsPanel;

    // screens the logged-in role may open (null = not logged in yet, nothing is blocked)
    private Set<String> allowedCards = null;

    private JPanel menuPanel;   // holds the sidebar buttons that the current role can see

    private JButton overviewBtn;
    private JButton patientsBtn;
    private JButton appointmentsBtn;
    private JButton doctorsbtn;
    private JButton queueBtn;
    private JButton consultationsBtn;
    private JButton pharmacyBtn;
    private JButton dispenseBtn;
    private JButton billingBtn;
    private JButton reportsBtn;

    public MainFrame() throws IOException {
       // deactivateButtons(logger_type);
        appointmentPanel = new AppointmentPanel();
        patientPanel = new PatientPanel();
        doctorsPanel = new DoctorsPanel();
        queuePanel = new QueuePanel(appointmentPanel.getQueueService(), AppointmentLinks::activeDoctorIds,
                AppointmentLinks::patientName, AppointmentLinks::doctorName);
        pharmacypanel = new PharmacyStorage();
        billingPanel = new BillingPanel();

        ConsultationRepository consultationRepo = new TextConsultationRepository();
        PrescriptionRepository prescriptionRepo = new PrescriptionRepository();
        ConsultationService consultationService = new ConsultationService(consultationRepo, HospitalData.PATIENTS, HospitalData.DOCTORS);
        VisitCompleter visitCompleter = new VisitCompleter(consultationRepo, prescriptionRepo, appointmentPanel.getAppointmentService());
        consultationPanel = new ConsultationPanel(consultationService, visitCompleter, appointmentPanel.getAppointmentService());
        dispensePanel = new DispensePanel(new DispensingService(prescriptionRepo, new PartialPolicy()));

        dashboardPanel = new DashboardPanel(new DashboardService(
                appointmentPanel.getAppointmentService(),
                appointmentPanel.getQueueService(),
                billingPanel.getService(),
                () -> {
                    try { return MedicineHandle.loadStorage(); }
                    catch (IOException ex) { return new java.util.ArrayList<Medicine>(); }
                }));

        reportsPanel = new ReportsPanel(billingPanel.getService(), appointmentPanel.getAppointmentService(), () -> {
            try { return MedicineHandle.loadStorage(); }
            catch (IOException ex) { return new java.util.ArrayList<Medicine>(); }
        });

        setTitle("Smart Hospital Management System");
        setSize(1198, 667);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Left menu
        add(buildMenu(), BorderLayout.WEST);

        // CardLayout
        contentPanel.setBackground(new Color(242, 245, 249));
        contentPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        contentPanel.add(dashboardPanel, OVERVIEW);
        contentPanel.add(patientPanel, PATIENTS);
        contentPanel.add(doctorsPanel, DOCTORS);
        contentPanel.add(appointmentPanel, APPOINTMENTS);
        contentPanel.add(queuePanel, QUEUE);
        contentPanel.add(consultationPanel, CONSULTATIONS);
        contentPanel.add(pharmacypanel, PHARMACY);
        contentPanel.add(dispensePanel, DISPENSE);
        contentPanel.add(billingPanel, BILLING);
        contentPanel.add(reportsPanel, REPORTS);

        add(contentPanel, BorderLayout.CENTER);

        // First screen the user sees
        showCard(OVERVIEW);
        this.setVisible(true);
    }

    private JPanel buildMenu() {
        Color sidebarBg = new Color(20, 42, 68);

        JPanel sidebar = new JPanel(new BorderLayout(0, 15));
        sidebar.setBackground(sidebarBg);
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setBorder(new EmptyBorder(18, 12, 18, 12));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 72, 105)),
                new EmptyBorder(0, 6, 12, 6)
        ));

        JLabel titleLabel = new JLabel("Smart Hospital");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        headerPanel.add(titleLabel);
        sidebar.add(headerPanel, BorderLayout.NORTH);

        menuPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        menuPanel.setOpaque(false);
        JPanel menu = menuPanel;

        overviewBtn = createMenuButton("Overview");
        patientsBtn = createMenuButton("Patients");
        doctorsbtn = createMenuButton("Doctors");
        appointmentsBtn = createMenuButton("Appointments");
        queueBtn = createMenuButton("Patient Queue");
        consultationsBtn = createMenuButton("Consultations");
        pharmacyBtn = createMenuButton("Pharmacy");
        dispenseBtn = createMenuButton("Dispensing");
        billingBtn = createMenuButton("Billing");
        reportsBtn = createMenuButton("Reports");

        overviewBtn.addActionListener(e -> showCard(OVERVIEW));
        patientsBtn.addActionListener(e -> showCard(PATIENTS));
        appointmentsBtn.addActionListener(e -> showCard(APPOINTMENTS));
        doctorsbtn.addActionListener(e -> showCard(DOCTORS));
        queueBtn.addActionListener(e -> showCard(QUEUE));
        consultationsBtn.addActionListener(e -> showCard(CONSULTATIONS));
        pharmacyBtn.addActionListener(e -> showCard(PHARMACY));
        dispenseBtn.addActionListener(e -> showCard(DISPENSE));
        billingBtn.addActionListener(e -> showCard(BILLING));
        reportsBtn.addActionListener(e -> showCard(REPORTS));

        menu.add(overviewBtn);
        menu.add(patientsBtn);
        menu.add(doctorsbtn);
        menu.add(appointmentsBtn);
        menu.add(queueBtn);
        menu.add(consultationsBtn);
        menu.add(pharmacyBtn);
        menu.add(dispenseBtn);
        menu.add(billingBtn);
        menu.add(reportsBtn);

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setOpaque(false);
        menuWrapper.add(menu, BorderLayout.NORTH);   // buttons keep their size and start from the top
        sidebar.add(menuWrapper, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Log out");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(180, 50, 50));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(0, 36));
        logoutBtn.addActionListener(e -> logout());

        sidebar.add(logoutBtn, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton("  " + text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(new Color(215, 225, 235));
        btn.setBackground(new Color(20, 42, 68));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 38));
        return btn;
    }

    public void showCard(String name) {
        // Unauthorized operation: a role cannot open a screen that is not in its list
        if (allowedCards != null && !allowedCards.contains(name)) {
            JOptionPane.showMessageDialog(this, "You are not authorized to open this screen.",
                    "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (OVERVIEW.equals(name)) {
            dashboardPanel.refresh();
        }
        if (APPOINTMENTS.equals(name)) {
            appointmentPanel.reloadDoctors();
            appointmentPanel.refreshTable();
        }
        else if (QUEUE.equals(name)) {
            queuePanel.reloadDoctors();
            queuePanel.refresh();
        }
        else if (CONSULTATIONS.equals(name)) {
            consultationPanel.refresh();
        }
        else if (DISPENSE.equals(name)) {
            dispensePanel.refresh();
        }
        else if (BILLING.equals(name)) {
            billingPanel.refresh();
        }
        else if (REPORTS.equals(name)) {
            reportsPanel.refresh();
        }

        highlightActiveButton(name);
        cardLayout.show(contentPanel, name);
    }

    private void highlightActiveButton(String name) {
        Color normalBg = new Color(20, 42, 68);
        Color activeBg = new Color(41, 86, 138);

        JButton[] allBtns = {overviewBtn, patientsBtn, doctorsbtn, appointmentsBtn, queueBtn, consultationsBtn, pharmacyBtn, dispenseBtn, billingBtn, reportsBtn};
        for (JButton b : allBtns) {
            b.setBackground(normalBg);
            b.setForeground(new Color(215, 225, 235));
        }

        JButton activeBtn = switch (name) {
            case OVERVIEW -> overviewBtn;
            case PATIENTS -> patientsBtn;
            case DOCTORS -> doctorsbtn;
            case APPOINTMENTS -> appointmentsBtn;
            case QUEUE -> queueBtn;
            case CONSULTATIONS -> consultationsBtn;
            case PHARMACY -> pharmacyBtn;
            case DISPENSE -> dispenseBtn;
            case BILLING -> billingBtn;
            case REPORTS -> reportsBtn;
            default -> null;
        };

        if (activeBtn != null) {
            activeBtn.setBackground(activeBg);
            activeBtn.setForeground(Color.WHITE);
        }
    }

    private JPanel buildPlaceholderPanel(String title, String subtitle) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        JLabel label = new JLabel("<html><center><h2>" + title + "</h2><p style='color:gray;'>" + subtitle + "</p></center></html>");
        p.add(label);
        return p;
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Log out",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginScr().setVisible(true);
        }
    }

    public void deactivateButtons(HospitalUser user) {
        String answer = user.role();
        setTitle("Smart Hospital - " + answer);

        allowedCards = null;   // let the first screen of the role open
        if (answer.equals("Administrator")) {
            allowedCards = Set.of(OVERVIEW, PATIENTS, DOCTORS, APPOINTMENTS, QUEUE, CONSULTATIONS, PHARMACY, DISPENSE, BILLING, REPORTS);
            showMenuButtons(overviewBtn, patientsBtn, doctorsbtn, appointmentsBtn, queueBtn,
                    consultationsBtn, pharmacyBtn, dispenseBtn, billingBtn, reportsBtn);
            showCard(OVERVIEW);
        } else if (answer.equals("Receptionist")) {
            allowedCards = Set.of(PATIENTS, APPOINTMENTS, QUEUE);
            showMenuButtons(patientsBtn, appointmentsBtn, queueBtn);
            showCard(PATIENTS);
        } else if (answer.equals("Doctor")) {
            allowedCards = Set.of(PATIENTS, APPOINTMENTS, QUEUE, CONSULTATIONS);
            showMenuButtons(patientsBtn, appointmentsBtn, queueBtn, consultationsBtn);
            showCard(CONSULTATIONS);
        } else if (answer.equals("Pharmacist")) {
            allowedCards = Set.of(PHARMACY, DISPENSE);
            showMenuButtons(pharmacyBtn, dispenseBtn);
            showCard(PHARMACY);
        } else if (answer.equals("Accountant")) {
            allowedCards = Set.of(BILLING, REPORTS);
            showMenuButtons(billingBtn, reportsBtn);
            showCard(BILLING);
        }
    }

    /** Shows only these buttons, from the top, in the order given. */
    private void showMenuButtons(JButton... buttons) {
        menuPanel.removeAll();
        for (JButton b : buttons) {
            menuPanel.add(b);
        }
        menuPanel.revalidate();
        menuPanel.repaint();
    }
}

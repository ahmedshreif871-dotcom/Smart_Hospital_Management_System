package appointment.gui;

import java.awt.Color;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import appointment.model.Appointment;
import appointment.model.QueueEntry.Priority;
import appointment.model.TimeSlot;
import appointment.repository.AppointmentRepository;
import appointment.repository.FileAppointmentRepository;
import appointment.repository.FileQueueRepository;
import appointment.service.AppointmentService;
import appointment.service.QueueService;
import hospital.AppointmentLinks;

/**
 * @author ahmed
 */
public class AppointmentPanel extends javax.swing.JPanel {

    private final AppointmentService appointmentService;
    private final QueueService queueService;
    private final Supplier<List<String>> doctorIdsSupplier;
    private final Supplier<List<String>> patientIdsSupplier;
    private final Function<String, String> patientNameResolver;
    private final Function<String, String> doctorNameResolver;

    private String viewMode = "DAY"; // DAY, WEEK, MONTH
    private final LocalDate baseDate = LocalDate.now();

    // Default constructor: wired to the real Patients and Doctors data (HospitalData)
    public AppointmentPanel() {
        this(new FileAppointmentRepository());
    }

    private AppointmentPanel(AppointmentRepository sharedRepo) {
        this(
            new AppointmentService(
                sharedRepo,
                AppointmentLinks.patientLookup(),
                AppointmentLinks.doctorLookup()
            ),
            new QueueService(sharedRepo, new FileQueueRepository()),
            AppointmentLinks::activeDoctorIds,
            AppointmentLinks::activePatientIds,
            AppointmentLinks::patientName,
            AppointmentLinks::doctorName
        );
    }

    public QueueService getQueueService() { return queueService; }
    public AppointmentService getAppointmentService() { return appointmentService; }
    public List<String> getDoctorIds()    { return doctorIdsSupplier.get(); }

    // Constructor الأساسي للربط مع باقي السيستم
    public AppointmentPanel(
            AppointmentService appointmentService,
            QueueService queueService,
            Supplier<List<String>> doctorIdsSupplier,
            Supplier<List<String>> patientIdsSupplier,
            Function<String, String> patientNameResolver,
            Function<String, String> doctorNameResolver) {
        this.appointmentService = appointmentService;
        this.queueService = queueService;
        this.doctorIdsSupplier = doctorIdsSupplier;
        this.patientIdsSupplier = patientIdsSupplier;
        this.patientNameResolver = patientNameResolver != null ? patientNameResolver : id -> id;
        this.doctorNameResolver = doctorNameResolver != null ? doctorNameResolver : id -> id;

        initComponents();
        setupPanelLogic();
    }

    private void setupPanelLogic() {
        jTextField1.setEditable(false);
        DateTimeFormatter headerFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
        jTextField1.setText(baseDate.format(headerFormatter));

        reloadDoctors();
        Doctors_combobox.addActionListener(e -> { if (!reloadingDoctors) refreshTable(); });

        AppointmentsTable.setDefaultEditor(Object.class, null);
        setupButtons();
        setViewMode("DAY");

    }

    /** Colors the buttons like the rest of the program and shows the row buttons only when a row is selected. */
    private void setupButtons() {
        ButtonStyle.apply(Book_btn, ButtonStyle.PRIMARY, 13);
        ButtonStyle.apply(Check_in_btn, ButtonStyle.SUCCESS, 13);
        ButtonStyle.apply(Reschedule_btn, ButtonStyle.INFO, 13);
        ButtonStyle.apply(Cancel_btn, ButtonStyle.DANGER, 13);
        ButtonStyle.apply(NoShow_btn, ButtonStyle.WARNING, 13);

        // keep the buttons' places in the layout while hidden, so the others do not move
        if (jPanel4.getLayout() instanceof javax.swing.GroupLayout gl) {
            gl.setHonorsVisibility(Check_in_btn, Boolean.FALSE);
            gl.setHonorsVisibility(Reschedule_btn, Boolean.FALSE);
            gl.setHonorsVisibility(Cancel_btn, Boolean.FALSE);
            gl.setHonorsVisibility(NoShow_btn, Boolean.FALSE);
        }
        AppointmentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateRowButtons();
        });
        updateRowButtons();
    }

    private void updateRowButtons() {
        boolean selected = AppointmentsTable.getSelectedRow() >= 0;
        Check_in_btn.setVisible(selected);
        Reschedule_btn.setVisible(selected);
        Cancel_btn.setVisible(selected);
        NoShow_btn.setVisible(selected);
    }

    private static final String ALL_DOCTORS = "All Doctors";
    private boolean reloadingDoctors = false;

    /** Label shown in the combo boxes: "D-0001 - Name". */
    private String doctorLabel(String doctorId) {
        String name = doctorNameResolver.apply(doctorId);
        return (name == null || name.equals(doctorId)) ? doctorId : doctorId + " - " + name;
    }

    /** Label shown in the patient combo box: "P-0001 - Name". */
    private String patientLabel(String patientId) {
        String name = patientNameResolver.apply(patientId);
        return (name == null || name.equals(patientId)) ? patientId : patientId + " - " + name;
    }

    private static String idOf(Object label) { return doctorIdOf(label); }

    /** Extracts the doctor id back from a combo label. */
    private static String doctorIdOf(Object label) {
        if (label == null) return null;
        String text = label.toString();
        int i = text.indexOf(" - ");
        return i < 0 ? text : text.substring(0, i);
    }

    /** Re-reads the active doctors so doctors added/edited in the Doctors screen appear here. */
    public void reloadDoctors() {
        Object previous = Doctors_combobox.getSelectedItem();
        String previousId = ALL_DOCTORS.equals(previous) ? null : doctorIdOf(previous);
        reloadingDoctors = true;
        try {
            Doctors_combobox.removeAllItems();
            Doctors_combobox.addItem(ALL_DOCTORS);
            for (String docId : doctorIdsSupplier.get()) {
                Doctors_combobox.addItem(doctorLabel(docId));
            }
            Doctors_combobox.setSelectedIndex(0);
            if (previousId != null) {
                for (int i = 1; i < Doctors_combobox.getItemCount(); i++) {
                    if (previousId.equals(doctorIdOf(Doctors_combobox.getItemAt(i)))) {
                        Doctors_combobox.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } finally {
            reloadingDoctors = false;
        }
    }

    private void setViewMode(String mode) {
        this.viewMode = mode;

        Color activeBg = new Color(0, 0, 153);
        Color inactiveBg = new Color(220, 225, 235);
        Color activeFg = Color.WHITE;
        Color inactiveFg = Color.BLACK;

        day_btn.setBackground(mode.equals("DAY") ? activeBg : inactiveBg);
        day_btn.setForeground(mode.equals("DAY") ? activeFg : inactiveFg);

        week_btn.setBackground(mode.equals("WEEK") ? activeBg : inactiveBg);
        week_btn.setForeground(mode.equals("WEEK") ? activeFg : inactiveFg);

        month_btn.setBackground(mode.equals("MONTH") ? activeBg : inactiveBg);
        month_btn.setForeground(mode.equals("MONTH") ? activeFg : inactiveFg);

        refreshTable();
    }

    public void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) AppointmentsTable.getModel();
        model.setRowCount(0);

        Object selectedObj = Doctors_combobox.getSelectedItem();
        String selectedDoctor = (selectedObj == null || ALL_DOCTORS.equals(selectedObj)) ? ALL_DOCTORS : doctorIdOf(selectedObj);

        LocalDate startRange = baseDate;
        LocalDate endRange = baseDate;
        if (viewMode.equals("WEEK")) {
            startRange = baseDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY));
            endRange = startRange.plusDays(6);
        } else if (viewMode.equals("MONTH")) {
            startRange = baseDate.withDayOfMonth(1);
            endRange = baseDate.withDayOfMonth(baseDate.lengthOfMonth());
        }

        List<Appointment> allAppointments = appointmentService.getAllAppointments();
        for (Appointment app : allAppointments) {
            LocalDate appDate = app.getSlot().date();

            if (appDate.isBefore(startRange) || appDate.isAfter(endRange)) {
                continue;
            }
            if (!selectedDoctor.equals(ALL_DOCTORS) && !app.getDoctorId().equals(selectedDoctor)) {
                continue;
            }

            model.addRow(new Object[]{
                app.getId(),
                patientNameResolver.apply(app.getPatientId()),
                doctorNameResolver.apply(app.getDoctorId()),
                appDate.toString(),
                app.getSlot().start() + " - " + app.getSlot().end(),
                app.getStatus().name()
            });
        }
    }

    private String getSelectedAppointmentId() {
        int row = AppointmentsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return AppointmentsTable.getValueAt(row, 0).toString();
    }

    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        day_btn = new javax.swing.JButton();
        week_btn = new javax.swing.JButton();
        month_btn = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        AppointmentsTable = new javax.swing.JTable();
        Doctors_combobox = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        NoShow_btn = new javax.swing.JButton();
        Cancel_btn = new javax.swing.JButton();
        Reschedule_btn = new javax.swing.JButton();
        Check_in_btn = new javax.swing.JButton();
        Book_btn = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 153));
        jLabel1.setText("Appointments");

        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 153, 51));
        jLabel2.setText("online");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(20, 20, 20))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 255, 255), 2, true));

        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel3.setText("Doctor Schedule");

        jTextField1.setText("//here will be //(day name) ,(day number) (month number) (year) ");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        day_btn.setBackground(new java.awt.Color(0, 0, 153));
        day_btn.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        day_btn.setForeground(new java.awt.Color(255, 255, 255));
        day_btn.setText("Day");
        day_btn.addActionListener(this::day_btnActionPerformed);

        week_btn.setBackground(new java.awt.Color(0, 0, 153));
        week_btn.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        week_btn.setForeground(new java.awt.Color(255, 255, 255));
        week_btn.setText("Week");
        week_btn.addActionListener(this::week_btnActionPerformed);

        month_btn.setBackground(new java.awt.Color(0, 0, 153));
        month_btn.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        month_btn.setForeground(new java.awt.Color(255, 255, 255));
        month_btn.setText("Month");
        month_btn.addActionListener(this::month_btnActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(day_btn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(week_btn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(month_btn)
                .addGap(12, 12, 12))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(day_btn)
                            .addComponent(week_btn)
                            .addComponent(month_btn))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        AppointmentsTable.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        AppointmentsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "Patient name", "Doctor name", "Date", "Time", "Status"
            }
        ));
        AppointmentsTable.setRowHeight(28);
        AppointmentsTable.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        AppointmentsTable.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jScrollPane1.setViewportView(AppointmentsTable);

        Doctors_combobox.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        Doctors_combobox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 153));
        jLabel4.setText("Select the doctor");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(Doctors_combobox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Doctors_combobox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        NoShow_btn.setText("No-Show");
        NoShow_btn.addActionListener(this::NoShow_btnActionPerformed);

        Cancel_btn.setText("Cancel");
        Cancel_btn.addActionListener(this::Cancel_btnActionPerformed);

        Reschedule_btn.setText("Reschedule");
        Reschedule_btn.addActionListener(this::Reschedule_btnActionPerformed);

        Check_in_btn.setText("Check-In");
        Check_in_btn.addActionListener(this::Check_in_btnActionPerformed);

        Book_btn.setText("Book Appointment");
        Book_btn.addActionListener(this::Book_btnActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(Book_btn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(Check_in_btn)
                .addGap(44, 44, 44)
                .addComponent(Reschedule_btn)
                .addGap(57, 57, 57)
                .addComponent(Cancel_btn)
                .addGap(42, 42, 42)
                .addComponent(NoShow_btn)
                .addGap(22, 22, 22))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(NoShow_btn)
                    .addComponent(Cancel_btn)
                    .addComponent(Reschedule_btn)
                    .addComponent(Check_in_btn)
                    .addComponent(Book_btn))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>                        

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {                                            
        // Display only
    }                                           

    private void day_btnActionPerformed(java.awt.event.ActionEvent evt) {                                        
        setViewMode("DAY");
    }                                       

    private void week_btnActionPerformed(java.awt.event.ActionEvent evt) {                                         
        setViewMode("WEEK");
    }                                        

    private void month_btnActionPerformed(java.awt.event.ActionEvent evt) {                                          
        setViewMode("MONTH");
    }                                         

    private void Book_btnActionPerformed(java.awt.event.ActionEvent evt) {                                         
        List<String> activePatients = patientIdsSupplier.get();
        if (activePatients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no active patients. Add a patient in the Patients screen first.",
                    "Book Appointment", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JComboBox<String> patientBox = new JComboBox<>();
        for (String patId : activePatients) patientBox.addItem(patientLabel(patId));
        List<String> activeDoctors = doctorIdsSupplier.get();
        if (activeDoctors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no active doctors. Add a doctor in the Doctors screen first.",
                    "Book Appointment", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JComboBox<String> doctorBox = new JComboBox<>();
        for (String docId : activeDoctors) doctorBox.addItem(doctorLabel(docId));
        if (Doctors_combobox.getSelectedIndex() > 0) {
            doctorBox.setSelectedItem(Doctors_combobox.getSelectedItem());
        }
        JTextField dateField = new JTextField(baseDate.toString());
        JTextField startField = new JTextField("11:00");
        JTextField durationField = new JTextField(String.valueOf(AppointmentLinks.doctorDuration(doctorIdOf(doctorBox.getSelectedItem()))));
        doctorBox.addActionListener(ev ->
                durationField.setText(String.valueOf(AppointmentLinks.doctorDuration(doctorIdOf(doctorBox.getSelectedItem())))));

        Object[] form = {
            "Patient:", patientBox,
            "Doctor:", doctorBox,
            "Date (YYYY-MM-DD):", dateField,
            "Start Time (HH:mm):", startField,
            "Duration (minutes):", durationField
        };

        int choice = JOptionPane.showConfirmDialog(this, form, "Book Appointment", JOptionPane.OK_CANCEL_OPTION);
        if (choice == JOptionPane.OK_OPTION) {
            try {
                String patientId = idOf(patientBox.getSelectedItem());
                String doctorId = doctorIdOf(doctorBox.getSelectedItem());
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                LocalTime start = LocalTime.parse(startField.getText().trim());
                int duration = Integer.parseInt(durationField.getText().trim());

                TimeSlot slot = new TimeSlot(date, start, start.plusMinutes(duration));
                String result = appointmentService.book(patientId, doctorId, slot);
                if ("OK".equals(result)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Appointment booked successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, result, "Booking Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format: " + ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }                                        

    private void Check_in_btnActionPerformed(java.awt.event.ActionEvent evt) {                                             
        String appId = getSelectedAppointmentId();
        if (appId == null) return;

        Priority[] priorities = Priority.values();
        Priority selectedPriority = (Priority) JOptionPane.showInputDialog(
                this,
                "Select patient priority for Queue:",
                "Check-In to Queue",
                JOptionPane.QUESTION_MESSAGE,
                null,
                priorities,
                Priority.NORMAL
        );

        if (selectedPriority != null) {
            String result = queueService.checkIn(appId, selectedPriority);
            if ("OK".equals(result)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Patient checked in and added to queue!");
            } else {
                JOptionPane.showMessageDialog(this, result, "Check-In Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }                                            

    private void Reschedule_btnActionPerformed(java.awt.event.ActionEvent evt) {                                               
        String appId = getSelectedAppointmentId();
        if (appId == null) return;

        JTextField dateField = new JTextField(baseDate.toString());
        JTextField startField = new JTextField("12:00");
        JTextField durationField = new JTextField("30");

        Object[] form = {
            "New Date (YYYY-MM-DD):", dateField,
            "New Start Time (HH:mm):", startField,
            "Duration (minutes):", durationField
        };

        int choice = JOptionPane.showConfirmDialog(this, form, "Reschedule Appointment " + appId, JOptionPane.OK_CANCEL_OPTION);
        if (choice == JOptionPane.OK_OPTION) {
            try {
                LocalDate newDate = LocalDate.parse(dateField.getText().trim());
                LocalTime newStart = LocalTime.parse(startField.getText().trim());
                int duration = Integer.parseInt(durationField.getText().trim());

                TimeSlot newSlot = new TimeSlot(newDate, newStart, newStart.plusMinutes(duration));
                String result = appointmentService.reschedule(appId, newSlot);
                if ("OK".equals(result)) {
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Appointment rescheduled successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, result, "Reschedule Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input format: " + ex.getMessage(), "Reschedule Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }                                              

    private void Cancel_btnActionPerformed(java.awt.event.ActionEvent evt) {                                           
        String appId = getSelectedAppointmentId();
        if (appId == null) return;

        int confirm = JOptionPane.showConfirmDialog(this, "Cancel appointment " + appId + "?", "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String result = appointmentService.cancel(appId);
            if ("OK".equals(result)) {
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, result, "Cancel Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }                                          

    private void NoShow_btnActionPerformed(java.awt.event.ActionEvent evt) {                                           
        String appId = getSelectedAppointmentId();
        if (appId == null) return;

        int confirm = JOptionPane.showConfirmDialog(this, "Mark appointment " + appId + " as NO-SHOW?", "Confirm No-Show", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String result = appointmentService.markNoShow(appId);
            if ("OK".equals(result)) {
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, result, "Action Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }                                          


    // Variables declaration - do not modify                     
    private javax.swing.JTable AppointmentsTable;
    private javax.swing.JButton Book_btn;
    private javax.swing.JButton Cancel_btn;
    private javax.swing.JButton Check_in_btn;
    private javax.swing.JComboBox<String> Doctors_combobox;
    private javax.swing.JButton NoShow_btn;
    private javax.swing.JButton Reschedule_btn;
    private javax.swing.JButton day_btn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JButton month_btn;
    private javax.swing.JButton week_btn;
    // End of variables declaration                   
}
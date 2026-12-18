package consultations.gui;

import appointment.model.Appointment;
import appointment.model.AppointmentStatus;
import appointment.service.AppointmentService;
import consultations.Consultation;
import consultations.ConsultationService;
import consultations.VisitCompleter;
import pharmacy.Medicine;
import pharmacy.files.MedicineHandle;
import prescriptions.PrescriptionBuilder;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Doctor's screen: open a consultation, record vitals/diagnosis/notes, write a prescription, complete the visit. */
public class ConsultationPanel extends JPanel {
    private static final Color NAVY = new Color(20, 42, 68);
    private static final Color GREEN = new Color(39, 150, 90);
    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private final ConsultationService service;
    private final VisitCompleter completer;
    private final AppointmentService appointments;

    private final JComboBox<String> appointmentBox = new JComboBox<>();
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JTextField bloodPressure = new JTextField();
    private final JTextField temperature = new JTextField();
    private final JTextField heartRate = new JTextField();
    private final JTextField weight = new JTextField();
    private final JTextArea symptoms = new JTextArea(4, 30);
    private final JTextArea diagnosis = new JTextArea(3, 30);
    private final JTextArea notes = new JTextArea(4, 30);
    private final JComboBox<String> medicineBox = new JComboBox<>();
    private final JTextField dosage = new JTextField();
    private final JTextField frequency = new JTextField();
    private final JTextField days = new JTextField();
    private final JTextField quantity = new JTextField();
    private final JTextField instructions = new JTextField();
    private final DefaultTableModel rxModel = new DefaultTableModel(
            new String[]{"Medicine", "Dosage", "Frequency", "Days", "Qty", "Instructions"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel statusLabel = new JLabel();

    private List<Appointment> openAppointments = new ArrayList<>();
    private List<Medicine> medicines = new ArrayList<>();
    private String consultationId = null;
    private PrescriptionBuilder prescription = new PrescriptionBuilder();

    public ConsultationPanel(ConsultationService service, VisitCompleter completer, AppointmentService appointments) {
        this.service = service;
        this.completer = completer;
        this.appointments = appointments;

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        add(buildTop(), BorderLayout.NORTH);
        add(buildHistory(), BorderLayout.WEST);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
        reset();
        refresh();
    }

    /** Reloads the in-progress appointments and the medicine list. */
    public void refresh() {
        openAppointments = new ArrayList<>();
        appointmentBox.removeAllItems();
        for (Appointment a : appointments.getAllAppointments()) {
            if (a.getStatus() == AppointmentStatus.IN_PROGRESS) {
                openAppointments.add(a);
                appointmentBox.addItem(a.getId() + "  |  patient " + a.getPatientId() + "  |  doctor " + a.getDoctorId());
            }
        }
        medicineBox.removeAllItems();
        try {
            medicines = MedicineHandle.loadStorage();
            for (Medicine m : medicines) medicineBox.addItem(m.getName() + "  (stock " + m.getQuantity() + ")");
        } catch (IOException e) {
            medicines = new ArrayList<>();
            error("Cannot read the medicine list: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------ actions

    private void openConsultation() {
        int i = appointmentBox.getSelectedIndex();
        if (i < 0) {
            error("No appointment is in progress. Call the patient and start the consultation from the Patient Queue first.");
            return;
        }
        Appointment a = openAppointments.get(i);
        Optional<Consultation> existing = service.findOpenForAppointment(a.getId());
        if (existing.isEmpty()) {
            String result = service.start(a.getPatientId(), a.getDoctorId(), a.getId());
            if (!result.equals(ConsultationService.OK)) {
                error(result);
                return;
            }
            existing = service.findOpenForAppointment(a.getId());
        }
        if (existing.isEmpty()) {
            error("Could not open the consultation.");
            return;
        }
        Consultation c = existing.get();
        reset();
        consultationId = c.getId();
        bloodPressure.setText(c.getBloodPressure());
        temperature.setText(c.getTemperature() == 0 ? "" : String.valueOf(c.getTemperature()));
        heartRate.setText(c.getHeartRate() == 0 ? "" : String.valueOf(c.getHeartRate()));
        weight.setText(c.getWeight() == 0 ? "" : String.valueOf(c.getWeight()));
        symptoms.setText(c.getSymptoms());
        diagnosis.setText(c.getDiagnosis());
        notes.setText(c.getNotes());
        for (Consultation old : service.historyOf(c.getPatientId()))
            if (!old.getId().equals(c.getId()))
                historyModel.addElement(old.getDate() + "  " + old.getDiagnosis() + "  [" + old.getStatus() + "]");
        if (historyModel.isEmpty()) historyModel.addElement("No previous visits.");
        statusLabel.setText("Consultation " + c.getId() + "  |  patient " + c.getPatientId() + "  |  doctor " + c.getDoctorId());
    }

    private boolean saveDetails() {
        if (consultationId == null) {
            error("Open a consultation first.");
            return false;
        }
        String t = temperature.getText().trim(), h = heartRate.getText().trim(), w = weight.getText().trim();
        if (!t.matches("\\d{1,3}(\\.\\d{1,2})?") || !h.matches("\\d{1,3}") || !w.matches("\\d{1,3}(\\.\\d{1,2})?")) {
            error("Temperature, heart rate and weight must be numbers.");
            return false;
        }
        String result = service.recordDetails(consultationId, symptoms.getText(), bloodPressure.getText(),
                Double.parseDouble(t), Integer.parseInt(h), Double.parseDouble(w), diagnosis.getText(), notes.getText());
        if (!result.equals(ConsultationService.OK)) {
            error(result);
            return false;
        }
        return true;
    }

    private void saveClicked() {
        if (saveDetails()) info("Details saved.");
    }

    private void addMedicine() {
        if (consultationId == null) {
            error("Open a consultation first.");
            return;
        }
        int i = medicineBox.getSelectedIndex();
        if (i < 0) {
            error("No medicine selected.");
            return;
        }
        String d = days.getText().trim(), q = quantity.getText().trim();
        if (!d.matches("\\d{1,3}") || !q.matches("\\d{1,4}")) {
            error("Days and quantity must be whole numbers.");
            return;
        }
        Medicine m = medicines.get(i);
        String result = prescription.addItem(m.getID(), m.getName(), dosage.getText(), frequency.getText(),
                Integer.parseInt(d), instructions.getText(), Integer.parseInt(q));
        if (!result.equals("OK")) {
            error(result);
            return;
        }
        rxModel.addRow(new Object[]{m.getName(), dosage.getText().trim(), frequency.getText().trim(), d, q, instructions.getText().trim()});
        dosage.setText("");
        frequency.setText("");
        days.setText("");
        quantity.setText("");
        instructions.setText("");
    }

    private void clearPrescription() {
        prescription = new PrescriptionBuilder();
        rxModel.setRowCount(0);
    }

    private void completeVisit() {
        if (!saveDetails()) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Complete this visit? The consultation will be closed and cannot be edited.",
                "Complete visit", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        String result = completer.completeVisit(consultationId, prescription);
        if (result.equals("OK")) {
            info("Visit completed.");
            reset();
            refresh();
        } else {
            error(result);
        }
    }

    private void reset() {
        consultationId = null;
        bloodPressure.setText("");
        temperature.setText("");
        heartRate.setText("");
        weight.setText("");
        symptoms.setText("");
        diagnosis.setText("");
        notes.setText("");
        historyModel.clear();
        clearPrescription();
        statusLabel.setText("Choose an appointment and press Open.");
    }

    // ------------------------------------------------------------ layout

    private JPanel buildTop() {
        JButton open = button("Open consultation", NAVY);
        open.addActionListener(e -> openConsultation());
        JButton reload = button("Refresh", NAVY);
        reload.addActionListener(e -> refresh());
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.add(label("Appointment in progress:"), BorderLayout.WEST);
        p.add(appointmentBox, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(reload);
        buttons.add(open);
        p.add(buttons, BorderLayout.EAST);
        return p;
    }

    private JPanel buildHistory() {
        JList<String> list = new JList<>(historyModel);
        list.setFont(FONT);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(230, 0));
        scroll.setBorder(BorderFactory.createTitledBorder("Previous visits"));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(scroll);
        return p;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT);

        JPanel vitals = new JPanel(new GridLayout(0, 2, 8, 10));
        vitals.add(label("Blood pressure (e.g. 120/80)"));
        vitals.add(bloodPressure);
        vitals.add(label("Temperature (30 - 45)"));
        vitals.add(temperature);
        vitals.add(label("Heart rate (20 - 250 bpm)"));
        vitals.add(heartRate);
        vitals.add(label("Weight (kg)"));
        vitals.add(weight);
        JPanel vitalsWrap = new JPanel(new BorderLayout());
        vitalsWrap.setBorder(new EmptyBorder(12, 12, 12, 12));
        vitalsWrap.add(vitals, BorderLayout.NORTH);
        tabs.addTab("Vitals", vitalsWrap);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(new EmptyBorder(12, 12, 12, 12));
        text.add(label("Symptoms"));
        text.add(new JScrollPane(symptoms));
        text.add(label("Diagnosis"));
        text.add(new JScrollPane(diagnosis));
        text.add(label("Clinical notes"));
        text.add(new JScrollPane(notes));
        tabs.addTab("Diagnosis & Notes", text);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(label("Medicine"));
        form.add(medicineBox);
        form.add(label("Dosage (e.g. 500mg)"));
        form.add(dosage);
        form.add(label("Frequency (e.g. 3 times daily)"));
        form.add(frequency);
        form.add(label("Duration (days)"));
        form.add(days);
        form.add(label("Quantity to dispense"));
        form.add(quantity);
        form.add(label("Instructions (optional)"));
        form.add(instructions);
        JButton add = button("Add medicine", NAVY);
        add.addActionListener(e -> addMedicine());
        JButton clear = button("Clear list", new Color(180, 50, 50));
        clear.addActionListener(e -> clearPrescription());
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        formButtons.add(clear);
        formButtons.add(add);
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(formButtons, BorderLayout.SOUTH);
        JPanel rx = new JPanel(new BorderLayout(0, 8));
        rx.setBorder(new EmptyBorder(12, 12, 12, 12));
        rx.add(top, BorderLayout.NORTH);
        rx.add(new JScrollPane(new JTable(rxModel)), BorderLayout.CENTER);
        tabs.addTab("Prescription", rx);
        return tabs;
    }

    private JPanel buildBottom() {
        JButton save = button("Save details", NAVY);
        save.addActionListener(e -> saveClicked());
        JButton complete = button("Complete visit", GREEN);
        complete.addActionListener(e -> completeVisit());
        statusLabel.setFont(FONT);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(complete);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(statusLabel, BorderLayout.CENTER);
        p.add(buttons, BorderLayout.EAST);
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT);
        return l;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private void info(String message) { JOptionPane.showMessageDialog(this, message, "Done", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String message) { JOptionPane.showMessageDialog(this, message, "Cannot continue", JOptionPane.WARNING_MESSAGE); }
}

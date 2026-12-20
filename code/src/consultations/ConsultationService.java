package consultations;

import doctors.service.DoctorService;
import patients.service.PatientService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for consultations. The GUI calls this class only.
 * Methods return "OK" or a readable error message (same style as AppointmentService).
 */
public class ConsultationService {

    public static final String OK = "OK";

    private final ConsultationRepository repo;
    private final PatientService patients;
    private final DoctorService doctors;

    public ConsultationService(ConsultationRepository repo, PatientService patients, DoctorService doctors) {
        this.repo = repo;
        this.patients = patients;
        this.doctors = doctors;
    }

    /** Opens a new consultation for a patient with a doctor. */
    public synchronized String start(String patientId, String doctorId, String appointmentId) {
        if (isBlank(patientId) || patients.find(patientId).filter(p -> p.isActive()).isEmpty())
            return "Patient not found or inactive.";
        if (isBlank(doctorId) || doctors.find(doctorId).filter(d -> d.isActive()).isEmpty())
            return "Doctor not found or inactive.";

        String apt = appointmentId == null ? "" : appointmentId.trim();
        if (!apt.isEmpty() && findOpenForAppointment(apt).isPresent())
            return "A consultation is already open for this appointment.";

        Consultation c = new ConsultationBuilder()
                .id(nextId())
                .patientId(patientId.trim())
                .doctorId(doctorId.trim())
                .appointmentId(apt)
                .build();
        return save(c);
    }

    /** Saves symptoms, vitals, diagnosis and notes of an open consultation. */
    public synchronized String recordDetails(String consultationId, String symptoms, String bloodPressure,
                                             double temperature, int heartRate, double weight,
                                             String diagnosis, String notes) {
        Optional<Consultation> opt = repo.findById(consultationId);
        if (opt.isEmpty()) return "Consultation not found.";
        Consultation c = opt.get();
        if (c.getStatus() != ConsultationStatus.IN_PROGRESS) return "This consultation is already completed.";

        // validation: plain if-checks, no exceptions
        if (isBlank(symptoms)) return "Symptoms are required.";
        if (bloodPressure == null || !bloodPressure.trim().matches("\\d{2,3}/\\d{2,3}"))
            return "Blood pressure must look like 120/80.";
        if (temperature < 30 || temperature > 45) return "Temperature must be between 30 and 45.";
        if (heartRate < 20 || heartRate > 250) return "Heart rate must be between 20 and 250.";
        if (weight < 1 || weight > 500) return "Weight must be between 1 and 500 kg.";
        if (!safe(symptoms) || !safe(diagnosis) || !safe(notes))
            return "Text cannot contain the '|' character or line breaks.";

        c.recordDetails(symptoms.trim(), bloodPressure.trim(), temperature, heartRate, weight,
                diagnosis == null ? "" : diagnosis.trim(), notes == null ? "" : notes.trim());
        return save(c);
    }

    public Optional<Consultation> findById(String consultationId) {
        return repo.findById(consultationId);
    }

    /** The open consultation of an appointment, if any (lets the GUI resume it). */
    public Optional<Consultation> findOpenForAppointment(String appointmentId) {
        for (Consultation c : repo.findAll())
            if (appointmentId.equals(c.getAppointmentId()) && c.getStatus() == ConsultationStatus.IN_PROGRESS)
                return Optional.of(c);
        return Optional.empty();
    }

    /** Previous visits of a patient, newest first. */
    public List<Consultation> historyOf(String patientId) {
        List<Consultation> list = new ArrayList<>(repo.findByPatient(patientId));
        list.sort(Comparator.comparing(Consultation::getDate).reversed());
        return list;
    }

    // ------------------------------------------------------------ helpers

    /** A failed save is reported to the user instead of crashing the app. */
    private String save(Consultation c) {
        try {
            repo.save(c);
            return OK;
        } catch (IllegalStateException e) {
            return "Could not save the consultation: " + e.getMessage();
        }
    }

    private String nextId() {
        int max = 0;
        for (Consultation c : repo.findAll()) {
            try {
                max = Math.max(max, Integer.parseInt(c.getId().replace("C-", "")));
            } catch (NumberFormatException ignored) { }
        }
        return String.format(java.util.Locale.ROOT, "C-%04d", max + 1);
    }

    private boolean safe(String s) { return s == null || s.matches("[^|\\r\\n]*"); }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}

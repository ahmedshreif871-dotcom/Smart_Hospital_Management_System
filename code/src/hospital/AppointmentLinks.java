package hospital;

import appointment.service.AppointmentService;
import doctors.model.Doctor;
import patients.model.Patient;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Connects the Appointment module to the real Patients and Doctors data
 * (HospitalData). The appointment package does not know about patients/doctors
 * packages; it only sees the small PatientLookup / DoctorLookup interfaces.
 */
public final class AppointmentLinks {

    private AppointmentLinks() {}

    public static AppointmentService.PatientLookup patientLookup() {
        return id -> id != null && HospitalData.PATIENTS.find(id.trim())
                .filter(Patient::isActive)
                .isPresent();
    }

    public static AppointmentService.DoctorLookup doctorLookup() {
        return new AppointmentService.DoctorLookup() {
            @Override public boolean existsAndActive(String doctorId) {
                return activeDoctor(doctorId).isPresent();
            }
            @Override public LocalTime getWorkStart(String doctorId) {
                return HospitalData.DOCTORS.find(doctorId).map(Doctor::getStart).orElse(LocalTime.MIN);
            }
            @Override public LocalTime getWorkEnd(String doctorId) {
                return HospitalData.DOCTORS.find(doctorId).map(Doctor::getEnd).orElse(LocalTime.MIN);
            }
            @Override public boolean worksOn(String doctorId, DayOfWeek day) {
                return HospitalData.DOCTORS.find(doctorId)
                        .map(d -> worksOnDay(d.getWorkingDays(), day))
                        .orElse(false);
            }
        };
    }

    /** IDs of all active doctors (used to fill the doctor combo boxes). */
    public static List<String> activeDoctorIds() {
        return HospitalData.DOCTORS.getAll().stream()
                .filter(Doctor::isActive)
                .map(Doctor::getId)
                .collect(Collectors.toList());
    }

    /** IDs of all active patients (used to fill the patient combo box). */
    public static List<String> activePatientIds() {
        return HospitalData.PATIENTS.getAll().stream()
                .filter(Patient::isActive)
                .map(Patient::getId)
                .collect(Collectors.toList());
    }

    public static String patientName(String patientId) {
        return HospitalData.PATIENTS.find(patientId).map(Patient::getName).orElse(patientId);
    }

    public static String doctorName(String doctorId) {
        return HospitalData.DOCTORS.find(doctorId).map(Doctor::getName).orElse(doctorId);
    }

    /** Default appointment length (minutes) configured for the doctor, or 30 if unknown. */
    public static int doctorDuration(String doctorId) {
        return HospitalData.DOCTORS.find(doctorId).map(Doctor::getDuration).orElse(30);
    }

    private static Optional<Doctor> activeDoctor(String doctorId) {
        if (doctorId == null) return Optional.empty();
        return HospitalData.DOCTORS.find(doctorId.trim()).filter(Doctor::isActive);
    }

    /**
     * Working days are free text ("Saturday,Monday", "Sat, Mon"...). A day matches when a
     * token starts with its first three letters. If nothing in the text is recognised as a
     * day, we do not block the booking.
     */
    static boolean worksOnDay(String workingDays, DayOfWeek day) {
        if (workingDays == null || workingDays.isBlank()) return true;
        String wanted = day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toLowerCase();
        boolean recognised = false;
        for (String token : workingDays.toLowerCase().split("[,;/\\s]+")) {
            if (token.length() < 3) continue;
            String prefix = token.substring(0, 3);
            for (DayOfWeek d : DayOfWeek.values()) {
                if (d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toLowerCase().equals(prefix)) {
                    recognised = true;
                }
            }
            if (prefix.equals(wanted)) return true;
        }
        return !recognised;
    }
}

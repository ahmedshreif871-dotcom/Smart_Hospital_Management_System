package appointment.model;

public class Appointment {
    private final String id;
    private final String patientId;
    private final String doctorId;
    private TimeSlot slot;
    private AppointmentStatus status;

    public Appointment(String id, String patientId, String doctorId, TimeSlot slot) {
        this(id, patientId, doctorId, slot, AppointmentStatus.BOOKED);
    }

    /** Used when loading a saved appointment from the file (keeps its saved status). */
    public Appointment(String id, String patientId, String doctorId, TimeSlot slot, AppointmentStatus status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.slot = slot;
        this.status = status;
    }

    public boolean changeStatus(AppointmentStatus next) {
        if (!status.canMoveTo(next)) {
            return false;
        }
        this.status = next;
        return true;
    }

    public boolean reschedule(TimeSlot newSlot) {
        if (status != AppointmentStatus.BOOKED) {
            return false;
        }
        this.slot = newSlot;
        return true;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public TimeSlot getSlot() { return slot; }
    public AppointmentStatus getStatus() { return status; }
}
package appointment.model;

import java.time.LocalTime;

public class QueueEntry {
    public enum Priority { NORMAL, HIGH, URGENT }
    public enum Status { WAITING, CALLED, IN_CONSULTATION, REMOVED }

    private final String token;
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final Priority priority;
    private final LocalTime checkInTime;
    private Status status;

    public QueueEntry(String token, String appointmentId, String patientId, String doctorId, Priority priority, LocalTime checkInTime) {
        this.token = token;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.priority = priority;
        this.checkInTime = checkInTime;
        this.status = Status.WAITING;
    }

    public String getToken() { return token; }
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public Priority getPriority() { return priority; }
    public LocalTime getCheckInTime() { return checkInTime; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
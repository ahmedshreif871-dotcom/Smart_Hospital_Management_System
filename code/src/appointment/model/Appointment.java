package appointment.model;

import appointment.model.state.AppointmentState;
import appointment.model.state.AppointmentStates;

public class Appointment {
    private final String id;
    private final String patientId;
    private final String doctorId;
    private TimeSlot slot;
    private AppointmentState state;

    public Appointment(String id, String patientId, String doctorId, TimeSlot slot) {
        this(id, patientId, doctorId, slot, AppointmentStatus.BOOKED);
    }

    /** Used when loading a saved appointment from the file (keeps its saved status). */
    public Appointment(String id, String patientId, String doctorId, TimeSlot slot, AppointmentStatus status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.slot = slot;
        this.state = AppointmentStates.forStatus(status);
    }

    //state behavioral
    //state of date determine if transitionTo is acceptable or not
    public boolean changeStatus(AppointmentStatus next) {
        AppointmentState nextState = state.transitionTo(next);
        if (nextState == null) {
            return false;
        }
        this.state = nextState;
        return true;
    }

    public boolean reschedule(TimeSlot newSlot) {
        if (!state.canReschedule()) {
            return false;
        }
        this.slot = newSlot;
        return true;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public TimeSlot getSlot() { return slot; }
    public AppointmentStatus getStatus() { return state.status(); }
}

package appointment.model.state;

import appointment.model.AppointmentStatus;

/** State-specific behavior for an appointment lifecycle state. */
public interface AppointmentState {
    AppointmentStatus status();

    /** Returns the next state when the transition is valid, otherwise null. */
    AppointmentState transitionTo(AppointmentStatus next);

    default boolean canReschedule() {
        return false;
    }
}

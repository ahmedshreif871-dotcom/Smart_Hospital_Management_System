package appointment.model.state;

import appointment.model.AppointmentStatus;

// state pattern
public interface AppointmentState {
    AppointmentStatus status();

    // Returns the next state when the transition is valid, otherwise null
    AppointmentState transitionTo(AppointmentStatus next);

    default boolean canReschedule() {
        return false;
    }
}

package appointment.model.state;

import appointment.model.AppointmentStatus;

public final class CancelledState implements AppointmentState {
    @Override public AppointmentStatus status() { return AppointmentStatus.CANCELLED; }
    @Override public AppointmentState transitionTo(AppointmentStatus next) { return null; }
}

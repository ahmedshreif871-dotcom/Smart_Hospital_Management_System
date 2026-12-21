package appointment.model.state;

import appointment.model.AppointmentStatus;

public final class CompletedState implements AppointmentState {
    @Override public AppointmentStatus status() { return AppointmentStatus.COMPLETED; }
    @Override public AppointmentState transitionTo(AppointmentStatus next) { return null; }
}

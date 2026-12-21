package appointment.model.state;

import appointment.model.AppointmentStatus;

public final class NoShowState implements AppointmentState {
    @Override public AppointmentStatus status() { return AppointmentStatus.NO_SHOW; }
    @Override public AppointmentState transitionTo(AppointmentStatus next) { return null; }
}

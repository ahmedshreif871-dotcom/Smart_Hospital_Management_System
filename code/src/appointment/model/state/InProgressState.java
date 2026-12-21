package appointment.model.state;

import appointment.model.AppointmentStatus;

public final class InProgressState implements AppointmentState {
    @Override public AppointmentStatus status() { return AppointmentStatus.IN_PROGRESS; }

    @Override
    public AppointmentState transitionTo(AppointmentStatus next) {
        return next == AppointmentStatus.COMPLETED ? new CompletedState() : null;
    }
}

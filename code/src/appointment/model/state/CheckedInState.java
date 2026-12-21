package appointment.model.state;

import appointment.model.AppointmentStatus;

public final class CheckedInState implements AppointmentState {
    @Override public AppointmentStatus status() { return AppointmentStatus.CHECKED_IN; }

    @Override
    public AppointmentState transitionTo(AppointmentStatus next) {
        return switch (next) {
            case IN_PROGRESS -> new InProgressState();
            case CANCELLED -> new CancelledState();
            default -> null;
        };
    }
}

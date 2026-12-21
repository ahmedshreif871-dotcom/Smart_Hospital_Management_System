package appointment.model.state;

import appointment.model.AppointmentStatus;

public final class BookedState implements AppointmentState {
    @Override public AppointmentStatus status() { return AppointmentStatus.BOOKED; }

    @Override
    public AppointmentState transitionTo(AppointmentStatus next) {
        return switch (next) {
            case CHECKED_IN -> new CheckedInState();
            case CANCELLED -> new CancelledState();
            case NO_SHOW -> new NoShowState();
            default -> null;
        };
    }

    @Override public boolean canReschedule() { return true; }
}

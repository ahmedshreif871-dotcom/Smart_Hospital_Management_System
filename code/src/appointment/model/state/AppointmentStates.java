package appointment.model.state;

import appointment.model.AppointmentStatus;

/** Creates the concrete State object matching a persisted appointment status. */
public final class AppointmentStates {
    private AppointmentStates() { }

    public static AppointmentState forStatus(AppointmentStatus status) {
        return switch (status) {
            case BOOKED -> new BookedState();
            case CHECKED_IN -> new CheckedInState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED -> new CompletedState();
            case CANCELLED -> new CancelledState();
            case NO_SHOW -> new NoShowState();
        };
    }
}

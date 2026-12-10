package appointment.model;

public enum AppointmentStatus {
    BOOKED, CHECKED_IN, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW;

    public boolean canMoveTo(AppointmentStatus next) {
        switch (this) {
            case BOOKED:
                return next == CHECKED_IN || next == CANCELLED || next == NO_SHOW;
            case CHECKED_IN:
                return next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS:
                return next == COMPLETED;
            default:
                return false; // COMPLETED, CANCELLED, NO_SHOW 
        }
    }
}
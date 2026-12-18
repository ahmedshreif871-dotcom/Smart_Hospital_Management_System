package consultations;

import appointment.service.AppointmentService;

/**
 * Step 3: moves the appointment to COMPLETED.
 * It runs last because an appointment cannot leave COMPLETED, so nothing after it may fail.
 * That is why undo() has nothing to do.
 */
public class CompleteAppointmentCommand extends VisitCommand {
    private final AppointmentService appointments;
    private final String appointmentId;

    public CompleteAppointmentCommand(AppointmentService appointments, String appointmentId) {
        this.appointments = appointments;
        this.appointmentId = appointmentId;
    }

    @Override
    public void execute() {
        String result = appointments.complete(appointmentId);
        if (!result.equals("OK")) throw new IllegalStateException(result);
    }

    @Override
    public void undo() {
        // nothing: this is the last step
    }
}

package consultations;

import appointment.service.AppointmentService;
import prescriptions.Prescription;
import prescriptions.PrescriptionBuilder;
import prescriptions.PrescriptionRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * The invoker of the Command pattern.
 * Completes a visit as one all-or-nothing operation: if any step fails,
 * the steps that already ran are undone in reverse order.
 */
public class VisitCompleter {
    private final ConsultationRepository consultations;
    private final PrescriptionRepository prescriptions;
    private final AppointmentService appointments;

    public VisitCompleter(ConsultationRepository consultations, PrescriptionRepository prescriptions,
                          AppointmentService appointments) {
        this.consultations = consultations;
        this.prescriptions = prescriptions;
        this.appointments = appointments;
    }

    /** Returns "OK" or the reason the visit could not be completed. The prescription may be null or empty. */
    public String completeVisit(String consultationId, PrescriptionBuilder prescription) {
        Deque<VisitCommand> done = new ArrayDeque<>();
        try {
            Optional<Consultation> opt = consultations.findById(consultationId);
            if (opt.isEmpty()) return "Consultation not found.";
            Consultation c = opt.get();
            if (c.getStatus() != ConsultationStatus.IN_PROGRESS) return "This consultation is already completed.";
            if (c.getDiagnosis() == null || c.getDiagnosis().isBlank())
                return "Record a diagnosis before completing the visit.";

            List<VisitCommand> steps = new ArrayList<>();
            steps.add(new SaveConsultationCommand(consultations, consultationId));
            if (prescription != null && prescription.itemCount() > 0) {
                Prescription rx = prescription.id(prescriptions.nextId()).consultationId(consultationId)
                        .patientId(c.getPatientId()).doctorId(c.getDoctorId()).build();
                steps.add(new SavePrescriptionCommand(prescriptions, rx));
            }
            if (!c.getAppointmentId().isBlank())
                steps.add(new CompleteAppointmentCommand(appointments, c.getAppointmentId()));

            for (VisitCommand step : steps) {
                step.execute();
                done.push(step);          // remember only what succeeded
            }
            return "OK";
        } catch (RuntimeException e) {
            while (!done.isEmpty()) {
                try {
                    done.pop().undo();
                } catch (RuntimeException ignored) { }
            }
            return "The visit could not be completed and nothing was changed: " + e.getMessage();
        }
    }
}

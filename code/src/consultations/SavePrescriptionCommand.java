package consultations;

import prescriptions.Prescription;
import prescriptions.PrescriptionRepository;

/** Step 2: saves the prescription. Undo deletes it. */
public class SavePrescriptionCommand extends VisitCommand {
    private final PrescriptionRepository repo;
    private final Prescription prescription;

    public SavePrescriptionCommand(PrescriptionRepository repo, Prescription prescription) {
        this.repo = repo;
        this.prescription = prescription;
    }

    @Override
    public void execute() {
        repo.save(prescription);
    }

    @Override
    public void undo() {
        repo.delete(prescription.getId());
    }
}

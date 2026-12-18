package consultations;

/** Step 1: marks the consultation as COMPLETED. Undo puts the old version back. */
public class SaveConsultationCommand extends VisitCommand {
    private final ConsultationRepository repo;
    private final String consultationId;
    private Consultation before;   // copy kept for undo

    public SaveConsultationCommand(ConsultationRepository repo, String consultationId) {
        this.repo = repo;
        this.consultationId = consultationId;
    }

    @Override
    public void execute() {
        before = repo.findById(consultationId)
                .orElseThrow(() -> new IllegalStateException("Consultation not found."));
        Consultation current = repo.findById(consultationId).get();
        if (!current.complete()) throw new IllegalStateException("Only an in-progress consultation can be completed.");
        repo.save(current);
    }

    @Override
    public void undo() {
        if (before != null) repo.save(before);
    }
}

package consultations;

/** Command pattern: one step of "complete the visit" that can be executed and undone. */
public abstract class VisitCommand {
    public abstract void execute();
    public abstract void undo();
}

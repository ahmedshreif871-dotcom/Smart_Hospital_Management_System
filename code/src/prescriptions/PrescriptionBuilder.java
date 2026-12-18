package prescriptions;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Builder pattern: collects the prescription step by step, then build() creates it. */
public class PrescriptionBuilder {
    // package-private so Prescription can read them
    String id, consultationId, patientId, doctorId;
    LocalDate date = LocalDate.now();
    PrescriptionStatus status = PrescriptionStatus.PENDING;
    final List<PrescriptionItem> items = new ArrayList<>();

    public PrescriptionBuilder id(String v) { this.id = v; return this; }
    public PrescriptionBuilder consultationId(String v) { this.consultationId = v; return this; }
    public PrescriptionBuilder patientId(String v) { this.patientId = v; return this; }
    public PrescriptionBuilder doctorId(String v) { this.doctorId = v; return this; }
    public PrescriptionBuilder date(LocalDate v) { this.date = v; return this; }
    public PrescriptionBuilder status(PrescriptionStatus v) { this.status = v; return this; }

    /** Adds a medicine line after checking it. Returns "OK" or the problem found. */
    public String addItem(int medicineId, String medicineName, String dosage, String frequency,
                          int durationDays, String instructions, int quantity) {
        if (isBlank(medicineName)) return "Choose a medicine.";
        if (isBlank(dosage)) return "Dosage is required.";
        if (isBlank(frequency)) return "Frequency is required.";
        if (durationDays < 1 || durationDays > 365) return "Duration must be between 1 and 365 days.";
        if (quantity < 1 || quantity > 1000) return "Quantity must be between 1 and 1000.";
        if (!safe(dosage) || !safe(frequency) || !safe(instructions))
            return "Text cannot contain the '|' character or line breaks.";
        items.add(new PrescriptionItem(medicineId, medicineName.trim(), dosage.trim(), frequency.trim(),
                durationDays, instructions == null ? "" : instructions.trim(), quantity, 0));
        return "OK";
    }

    /** Used by the repository to restore an item that was already saved. */
    PrescriptionBuilder addLoadedItem(PrescriptionItem item) {
        items.add(item);
        return this;
    }

    public int itemCount() { return items.size(); }

    public Prescription build() {
        if (isBlank(id) || isBlank(consultationId) || isBlank(patientId) || isBlank(doctorId) || items.isEmpty())
            throw new IllegalStateException("A prescription needs an id, consultation, patient, doctor and at least one medicine.");
        return new Prescription(this);
    }

    private boolean safe(String s) { return s == null || s.matches("[^|\\r\\n]*"); }
    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}

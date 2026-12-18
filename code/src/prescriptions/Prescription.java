package prescriptions;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Prescription {
    private final String id;
    private final String consultationId;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private final List<PrescriptionItem> items;
    private PrescriptionStatus status;

    // package-private: created only by PrescriptionBuilder
    Prescription(PrescriptionBuilder b) {
        this.id = b.id;
        this.consultationId = b.consultationId;
        this.patientId = b.patientId;
        this.doctorId = b.doctorId;
        this.date = b.date;
        this.items = new ArrayList<>(b.items);
        this.status = b.status;
    }

    /** Recomputes the status from what was dispensed so far (a rejected prescription stays rejected). */
    public void updateStatus() {
        if (status == PrescriptionStatus.REJECTED) return;
        boolean allDone = true, anyDone = false;
        for (PrescriptionItem item : items) {
            if (item.remaining() > 0) allDone = false;
            if (item.getDispensedQuantity() > 0) anyDone = true;
        }
        if (allDone) status = PrescriptionStatus.DISPENSED;
        else if (anyDone) status = PrescriptionStatus.PARTIALLY_DISPENSED;
        else status = PrescriptionStatus.PENDING;
    }

    /** A prescription can be rejected only while nothing has been dispensed. */
    public boolean reject() {
        if (status != PrescriptionStatus.PENDING) return false;
        status = PrescriptionStatus.REJECTED;
        return true;
    }

    public String getId() { return id; }
    public String getConsultationId() { return consultationId; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDate getDate() { return date; }
    public List<PrescriptionItem> getItems() { return Collections.unmodifiableList(items); }
    public PrescriptionStatus getStatus() { return status; }
}

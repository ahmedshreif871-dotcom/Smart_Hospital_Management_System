package pharmacy;

import pharmacy.files.MedicineHandle;
import prescriptions.Prescription;
import prescriptions.PrescriptionItem;
import prescriptions.PrescriptionRepository;
import prescriptions.PrescriptionStatus;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Dispenses prescriptions from the pharmacy stock.
 * Stock changes happen inside synchronized(MedicineHandle.class), the same lock the
 * MedicineHandle methods use, so two dispensing operations can never overwrite each other.
 */
public class DispensingService {
    private final PrescriptionRepository prescriptions;
    private DispensePolicy policy;

    public DispensingService(PrescriptionRepository prescriptions, DispensePolicy policy) {
        this.prescriptions = prescriptions;
        this.policy = policy;
    }

    public void setPolicy(DispensePolicy policy) { this.policy = policy; }

    public List<Prescription> pending() { return prescriptions.findPending(); }

    /** Units of a medicine on the shelf, or -1 if it does not exist / the file cannot be read. */
    public int stockOf(int medicineId) {
        try {
            for (Medicine m : MedicineHandle.loadStorage())
                if (m.getID() == medicineId) return m.getQuantity();
        } catch (IOException ignored) { }
        return -1;
    }

    /** Returns "OK" (fully dispensed), a "Partially dispensed..." note, or the reason nothing happened. */
    public String dispense(String prescriptionId) {
        synchronized (MedicineHandle.class) {
            Optional<Prescription> opt = prescriptions.findById(prescriptionId);
            if (opt.isEmpty()) return "Prescription not found.";
            Prescription rx = opt.get();
            if (rx.getStatus() == PrescriptionStatus.DISPENSED || rx.getStatus() == PrescriptionStatus.REJECTED)
                return "This prescription is already " + rx.getStatus() + ".";

            List<Medicine> stock;
            try {
                stock = MedicineHandle.loadStorage();
            } catch (IOException e) {
                return "Cannot read the pharmacy stock: " + e.getMessage();
            }

            Map<Integer, Integer> taken = new HashMap<>();   // medicineId -> units taken from stock
            for (PrescriptionItem item : rx.getItems()) {
                if (item.remaining() == 0) continue;
                Medicine m = find(stock, item.getMedicineId());
                if (m == null) continue;
                int amount = policy.amountToDispense(item.remaining(), m.getQuantity());
                if (amount <= 0) continue;
                m.setQuantity(m.getQuantity() - amount);
                item.dispense(amount);
                taken.merge(m.getID(), amount, Integer::sum);
            }
            if (taken.isEmpty()) return "Nothing was dispensed: the medicines are out of stock or not found.";
            rx.updateStatus();

            try {
                MedicineHandle.saveStorage(stock);
            } catch (IOException e) {
                return "Cannot update the pharmacy stock: " + e.getMessage();
            }

            try {
                prescriptions.save(rx);
            } catch (IllegalStateException e) {
                // The stock is already reduced but the prescription was not saved: put the stock back.
                for (Medicine m : stock)
                    if (taken.containsKey(m.getID())) m.setQuantity(m.getQuantity() + taken.get(m.getID()));
                try {
                    MedicineHandle.saveStorage(stock);
                    return "Could not save the prescription, the stock was restored: " + e.getMessage();
                } catch (IOException io) {
                    return "Could not save the prescription AND could not restore the stock. Check the pharmacy files.";
                }
            }
            boolean full = rx.getStatus() == PrescriptionStatus.DISPENSED;
            billing.util.ActivityLog.getInstance().add(billing.util.ActivityLog.PHARMACY, "Prescription " + prescriptionId + (full ? " dispensed" : " partially dispensed"));
            return full ? "OK" : "Partially dispensed: some medicines are short or out of stock.";
        }
    }

    /** Rejects a prescription that has not been dispensed at all. */
    public String reject(String prescriptionId) {
        synchronized (MedicineHandle.class) {
            Optional<Prescription> opt = prescriptions.findById(prescriptionId);
            if (opt.isEmpty()) return "Prescription not found.";
            Prescription rx = opt.get();
            if (!rx.reject()) return "Only a prescription with nothing dispensed can be rejected.";
            try {
                prescriptions.save(rx);
            } catch (IllegalStateException e) {
                return "Could not save the prescription: " + e.getMessage();
            }
            return "OK";
        }
    }

    private Medicine find(List<Medicine> stock, int id) {
        for (Medicine m : stock) if (m.getID() == id) return m;
        return null;
    }
}

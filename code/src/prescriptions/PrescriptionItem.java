package prescriptions;

/** One medicine line inside a prescription. */
public class PrescriptionItem {
    private final int medicineId;
    private final String medicineName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private final int quantity;
    private int dispensedQuantity;

    public PrescriptionItem(int medicineId, String medicineName, String dosage, String frequency,
                            int durationDays, String instructions, int quantity, int dispensedQuantity) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
        this.quantity = quantity;
        this.dispensedQuantity = dispensedQuantity;
    }

    /** How many units are still waiting to be dispensed. */
    public int remaining() { return quantity - dispensedQuantity; }

    /** Records that some units were handed to the patient (never more than what remains). */
    public void dispense(int amount) {
        if (amount > 0 && amount <= remaining()) dispensedQuantity += amount;
    }

    public int getMedicineId() { return medicineId; }
    public String getMedicineName() { return medicineName; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getDurationDays() { return durationDays; }
    public String getInstructions() { return instructions; }
    public int getQuantity() { return quantity; }
    public int getDispensedQuantity() { return dispensedQuantity; }
}

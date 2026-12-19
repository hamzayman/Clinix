package hospital.model.Consultation;

// one medicine line inside a prescription
public class PrescriptionItem {
    private final String medicationId;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private final int quantity;
    private int dispensedQuantity;
    public PrescriptionItem(String medicationId, String medicationName, String dosage,
                            String frequency, int durationDays, String instructions,
                            int quantity, int dispensedQuantity) {
        this.medicationId = medicationId;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions == null ? "" : instructions;
        this.quantity = quantity;
        this.dispensedQuantity = dispensedQuantity;
    }
    public int getRemainingQuantity() { return Math.max(0, quantity - dispensedQuantity); }
    public void addDispensed(int amount) {
        if (amount > 0) dispensedQuantity = Math.min(quantity, dispensedQuantity + amount);
    }
    public String getMedicationId()   { return medicationId; }
    public String getMedicationName() { return medicationName; }
    public String getDosage()         { return dosage; }
    public String getFrequency()      { return frequency; }
    public int getDurationDays()      { return durationDays; }
    public String getInstructions()   { return instructions; }
    public int getQuantity()          { return quantity; }
    public int getDispensedQuantity() { return dispensedQuantity; }
}

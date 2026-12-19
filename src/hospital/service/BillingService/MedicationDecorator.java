package hospital.service.BillingService;

// adds a medication charge onto a Charge
public class MedicationDecorator extends ChargeDecorator {
    private final String medicationName;
    private final int quantity;
    private final double unitPrice;

    public MedicationDecorator(Charge wrapped, String medicationName, int quantity, double unitPrice) {
        super(wrapped);
        this.medicationName = medicationName;
        this.quantity = Math.max(0, quantity);
        this.unitPrice = Math.max(0, unitPrice);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + " + medicationName + " x" + quantity;
    }

    @Override
    public double getAmount() {
        return wrapped.getAmount() + (quantity * unitPrice);
    }
}

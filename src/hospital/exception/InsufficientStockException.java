package hospital.exception;

// when pharmacy tries to dispense more medication than what is in stock
public class InsufficientStockException extends HospitalException {
    private final String medicationName;
    private final int available;
    private final int requested;
    public InsufficientStockException(String medicationName, int available, int requested) {
        super("Not enough stock for '" + medicationName + "': available " + available + ", requested " + requested + ".");
        this.medicationName = medicationName;
        this.available = available;
        this.requested = requested;
    }
    public String getMedicationName() { return medicationName; }
    public int getAvailable()         { return available; }
    public int getRequested()         { return requested; }
}

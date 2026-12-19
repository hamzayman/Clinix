package hospital.payment;

public final class InvoiceItem {
    private final String description;
    private final int quantity;
    private final double unitPrice;

    public InvoiceItem(String description, int quantity, double unitPrice) {
        this.description = description.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public double getAmount()      { return Money.round(quantity * unitPrice); }
    public String getDescription() { return description; }
    public int getQuantity()       { return quantity; }
    public double getUnitPrice()   { return unitPrice; }
}

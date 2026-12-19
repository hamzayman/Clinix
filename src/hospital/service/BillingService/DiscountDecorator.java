package hospital.service.BillingService;

// subtracts a discount from a Charge without going below zero
public class DiscountDecorator extends ChargeDecorator {
    private final double discount;

    public DiscountDecorator(Charge wrapped, double discount) {
        super(wrapped);
        this.discount = Math.max(0, discount);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " - Discount (EGP " + discount + ")";
    }

    @Override
    public double getAmount() {
        return Math.max(0, wrapped.getAmount() - discount);
    }
}

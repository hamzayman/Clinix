package hospital.service.BillingService;

// base decorator wrapping another Charge
public abstract class ChargeDecorator implements Charge {
    protected final Charge wrapped;

    protected ChargeDecorator(Charge wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getDescription() { return wrapped.getDescription(); }

    @Override
    public double getAmount() { return wrapped.getAmount(); }
}

package hospital.service.BillingService;

// adds an extra service (e.g. ECG, lab test) onto a Charge
public class ExtraServiceDecorator extends ChargeDecorator {
    private final String serviceName;
    private final double price;

    public ExtraServiceDecorator(Charge wrapped, String serviceName, double price) {
        super(wrapped);
        this.serviceName = serviceName;
        this.price = Math.max(0, price);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + " + serviceName;
    }

    @Override
    public double getAmount() {
        return wrapped.getAmount() + price;
    }
}

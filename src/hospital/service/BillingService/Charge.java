package hospital.service.BillingService;

// component interface for the Decorator pattern in invoice pricing
public interface Charge {
    String getDescription();
    double getAmount();
}

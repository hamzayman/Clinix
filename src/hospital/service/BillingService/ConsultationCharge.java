package hospital.service.BillingService;

// base charge for a doctor's consultation
public class ConsultationCharge implements Charge {
    private final double fee;

    public ConsultationCharge(double fee) {
        this.fee = Math.max(0, fee);
    }

    @Override
    public String getDescription() { return "Consultation Fee"; }

    @Override
    public double getAmount() { return fee; }
}

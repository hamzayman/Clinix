package hospital.service.BillingService;

// everything that can be priced on one visit invoice; a blank name means that part is not used
public record VisitCharges(double consultationFee,
                           String extraService, double extraPrice,
                           String medicationName, int medicationQuantity, double medicationUnitPrice,
                           double discount) {

    public static VisitCharges consultationOnly(double fee) {
        return new VisitCharges(fee, null, 0, null, 0, 0, 0);
    }

    public boolean hasExtraService() { return extraService != null && !extraService.isBlank(); }

    public boolean hasMedication() { return medicationName != null && !medicationName.isBlank(); }
}
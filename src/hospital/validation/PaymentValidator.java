package hospital.validation;

import java.util.Set;

public class PaymentValidator {
    public static final String AMOUNT = "amount", METHOD = "method";
    public static final Set<String> METHODS = Set.of("Cash", "Card", "Insurance", "Transfer");

    public ValidationResult validate(double amount, double remainingBalance, String method) {
        ValidationResult r = new ValidationResult();
        if (Double.isNaN(amount) || amount <= 0)
            r.add(AMOUNT, "Payment must be greater than 0.");
        else if (amount > remainingBalance)
            r.add(AMOUNT, "Payment cannot exceed the remaining balance (EGP " + remainingBalance + ").");
        if (method == null || !METHODS.contains(method.trim()))
            r.add(METHOD, "Choose a payment method.");
        return r;
    }
}
package hospital.payment;

import java.time.LocalDate;

public final class Payment {
    private final String paymentId;
    private final double amount;
    private final LocalDate date;
    private final String method;

    public Payment(String paymentId, double amount, LocalDate date, String method) {
        this.paymentId = paymentId;
        this.amount = Money.round(amount);
        this.date = date;
        this.method = method.trim();
    }

    public String getPaymentId() { return paymentId; }
    public double getAmount()    { return amount; }
    public LocalDate getDate()   { return date; }
    public String getMethod()    { return method; }
}
package hospital.payment;



import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Invoice {
    private final String invoiceId;
    private final String patientId;
    private final LocalDate date;
    private double discount;
    private final List<InvoiceItem> items = new ArrayList<>();   // composition
    private final List<Payment> payments = new ArrayList<>();    // composition

    public Invoice(String invoiceId, String patientId, LocalDate date) {
        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.date = date == null ? LocalDate.now() : date;
    }

    public void addItem(InvoiceItem item) {
        items.add(item);
    }

    public void setDiscount(double discount) {
        this.discount = Money.round(discount);
    }

    public double getSubtotal() {
        return Money.round(items.stream().mapToDouble(InvoiceItem::getAmount).sum());
    }
    public double getTotal() {
        return Money.round(getSubtotal() - discount);
    }
    public double getPaidAmount() {
        return Money.round(payments.stream().mapToDouble(Payment::getAmount).sum());
    }
    public double getRemainingBalance() {
        return Money.round(getTotal() - getPaidAmount());
    }

    public InvoiceState getState() {
        if (getPaidAmount() <= 0)          return InvoiceState.UNPAID;
        if (getRemainingBalance() <= 0)    return InvoiceState.PAID;
        return InvoiceState.PARTIALLY_PAID;
    }

 
    public void recordPayment(Payment p) {
        payments.add(p);
    }

    public String getInvoiceId()  { return invoiceId; }
    public String getPatientId()  { return patientId; }
    public LocalDate getDate()    { return date; }
    public double getDiscount()   { return discount; }
    public List<InvoiceItem> getItems()  { return List.copyOf(items); }
    public List<Payment> getPayments()   { return List.copyOf(payments); }

    @Override public boolean equals(Object o) { 
        return o instanceof Invoice i && invoiceId.equals(i.invoiceId); }
    @Override public int hashCode()           { 
        return invoiceId.hashCode(); }
}
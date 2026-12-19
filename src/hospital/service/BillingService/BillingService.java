package hospital.service.BillingService;

import hospital.exception.*;
import hospital.model.User;
import hospital.payment.*;
import hospital.repository.InvoiceRepository;
import hospital.security.Permission;
import hospital.service.BaseService;
import hospital.util.IdGenerator;
import hospital.validation.PaymentValidator;
import hospital.validation.ValidationResult;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// business rules for invoices, charges, discounts, and payments
public class BillingService extends BaseService {
    private final InvoiceRepository invoiceRepo;
    private final PaymentValidator validator;

    public BillingService(InvoiceRepository invoiceRepo, PaymentValidator validator) {
        this.invoiceRepo = invoiceRepo;
        this.validator = validator;
    }

    public BillingService(InvoiceRepository invoiceRepo) {
        this(invoiceRepo, new PaymentValidator());
    }

    public synchronized Invoice generateInvoice(User user, String patientId, double consultationFee)
            throws HospitalException {
        requirePermission(user, Permission.GENERATE_INVOICE);
        if (patientId == null || patientId.isBlank()) {
            throw new InvalidInputException("patientId", "Patient ID is required.");
        }
        if (Double.isNaN(consultationFee) || consultationFee < 0) {
            throw new InvalidInputException("consultationFee", "Consultation fee cannot be negative.");
        }
        Invoice inv = new Invoice(invoiceRepo.nextId(), patientId.trim(), LocalDate.now());
        if (consultationFee > 0) {
            inv.addItem(new InvoiceItem("Consultation Fee", 1, consultationFee));
        }
        invoiceRepo.save(inv);
        return inv;
    }

    // builds an invoice directly from a decorated Charge chain
    public synchronized Invoice generateInvoice(User user, String patientId, Charge charge)
            throws HospitalException {
        requirePermission(user, Permission.GENERATE_INVOICE);
        if (patientId == null || patientId.isBlank()) {
            throw new InvalidInputException("patientId", "Patient ID is required.");
        }
        if (charge == null || charge.getAmount() < 0) {
            throw new InvalidInputException("charge", "Charge must be valid.");
        }
        Invoice inv = new Invoice(invoiceRepo.nextId(), patientId.trim(), LocalDate.now());
        inv.addItem(new InvoiceItem(charge.getDescription(), 1, charge.getAmount()));
        invoiceRepo.save(inv);
        return inv;
    }

    public synchronized void addCharge(User user, String invoiceId, String description,
                                       int quantity, double unitPrice) throws HospitalException {
        requirePermission(user, Permission.GENERATE_INVOICE);
        if (description == null || description.isBlank()) {
            throw new InvalidInputException("description", "Charge description is required.");
        }
        if (quantity <= 0) {
            throw new InvalidInputException("quantity", "Quantity must be at least 1.");
        }
        if (Double.isNaN(unitPrice) || unitPrice < 0) {
            throw new InvalidInputException("unitPrice", "Unit price cannot be negative.");
        }
        Invoice inv = requireExisting(invoiceId);
        inv.addItem(new InvoiceItem(description.trim(), quantity, unitPrice));
        invoiceRepo.save(inv);
    }

    public synchronized void applyDiscount(User user, String invoiceId, double amount)
            throws HospitalException {
        requirePermission(user, Permission.GENERATE_INVOICE);
        Invoice inv = requireExisting(invoiceId);
        if (Double.isNaN(amount) || amount < 0 || amount > inv.getSubtotal()) {
            throw new InvalidInputException("discount",
                    "Discount must be between 0 and subtotal (EGP " + inv.getSubtotal() + ").");
        }
        inv.setDiscount(amount);
        invoiceRepo.save(inv);
    }

    public synchronized Payment recordPayment(User user, String invoiceId, double amount, String method)
            throws HospitalException {
        requirePermission(user, Permission.RECORD_PAYMENT);
        Invoice inv = requireExisting(invoiceId);
        requireValid(validator.validate(amount, inv.getRemainingBalance(), method));

        Payment payment = new Payment(nextPaymentId(inv), amount, LocalDate.now(), method.trim());
        inv.recordPayment(payment);
        invoiceRepo.save(inv);
        return payment;
    }

    public List<Payment> getPaymentHistory(User user, String invoiceId) throws HospitalException {
        requireAnyPermission(user, Permission.VIEW_BILLING_REPORTS,
                Permission.RECORD_PAYMENT, Permission.GENERATE_INVOICE);
        return requireExisting(invoiceId).getPayments();
    }

    public List<Invoice> getUnpaidInvoices(User user) throws UnauthorizedException {
        requireAnyPermission(user, Permission.VIEW_BILLING_REPORTS,
                Permission.RECORD_PAYMENT, Permission.GENERATE_INVOICE);
        return invoiceRepo.findUnpaid();
    }

    public List<Invoice> getPatientInvoices(User user, String patientId) throws UnauthorizedException {
        requireAnyPermission(user, Permission.VIEW_BILLING_REPORTS,
                Permission.RECORD_PAYMENT, Permission.GENERATE_INVOICE);
        return invoiceRepo.findByPatient(patientId);
    }

    // ---- helpers ----
    private void requireValid(ValidationResult r) throws InvalidInputException {
        if (!r.isValid()) throw new InvalidInputException(r.firstField(), r.firstMessage());
    }

    private Invoice requireExisting(String id) throws EntityNotFoundException {
        Invoice inv = invoiceRepo.findById(id);
        if (inv == null) throw new EntityNotFoundException("Invoice", id);
        return inv;
    }

    private String nextPaymentId(Invoice inv) {
        List<String> ids = new ArrayList<>();
        for (Payment p : inv.getPayments()) ids.add(p.getPaymentId());
        return IdGenerator.next("PAY", 1, 3, ids);
    }
}

package hospital.repository;

import hospital.exception.StorageException;
import hospital.payment.*;
import hospital.util.IdGenerator;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

// format: invoiceId|patientId|date|discount|desc~qty~price;...|payId~amount~date~method;...
public class InvoiceRepository extends FileRepository<Invoice> {
    public InvoiceRepository() throws StorageException { this(Paths.get("data", "invoices.txt")); }
    public InvoiceRepository(Path file) throws StorageException { super(file); }

    @Override protected String idOf(Invoice i) { return i.getInvoiceId(); }

    // generates the next invoice ID like INV-1001
    public synchronized String nextId() {
        return IdGenerator.next("INV", 1001, 4, allIds());
    }

    @Override protected String toLine(Invoice inv) {
        StringBuilder items = new StringBuilder();
        for (InvoiceItem it : inv.getItems()) {
            if (!items.isEmpty()) items.append(";");
            items.append(String.join("~", clean(it.getDescription()),
                    String.valueOf(it.getQuantity()), String.valueOf(it.getUnitPrice())));
        }
        StringBuilder pays = new StringBuilder();
        for (Payment p : inv.getPayments()) {
            if (!pays.isEmpty()) pays.append(";");
            pays.append(String.join("~", p.getPaymentId(), String.valueOf(p.getAmount()),
                    p.getDate().toString(), clean(p.getMethod())));
        }
        return String.join("|", inv.getInvoiceId(), inv.getPatientId(),
                inv.getDate().toString(), String.valueOf(inv.getDiscount()),
                items.toString(), pays.toString());
    }

    @Override protected Invoice fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 6) throw new StorageException("Corrupted invoice record: " + line, null);
        try {
            Invoice inv = new Invoice(f[0], f[1], LocalDate.parse(f[2]));
            inv.setDiscount(Double.parseDouble(f[3]));
            if (!f[4].isBlank()) {
                for (String part : f[4].split(";")) {
                    String[] it = part.split("~", -1);
                    if (it.length != 3) throw new StorageException("Corrupted invoice item: " + part, null);
                    inv.addItem(new InvoiceItem(it[0], Integer.parseInt(it[1]), Double.parseDouble(it[2])));
                }
            }
            if (!f[5].isBlank()) {
                for (String part : f[5].split(";")) {
                    String[] p = part.split("~", -1);
                    if (p.length != 4) throw new StorageException("Corrupted payment record: " + part, null);
                    inv.recordPayment(new Payment(p[0], Double.parseDouble(p[1]), LocalDate.parse(p[2]), p[3]));
                }
            }
            return inv;
        } catch (RuntimeException e) {
            throw new StorageException("Corrupted invoice record: " + line, e);
        }
    }

    public List<Invoice> findByPatient(String patientId) {
        return findAll().stream()
                .filter(i -> i.getPatientId().equals(patientId))
                .toList();
    }

    public List<Invoice> findUnpaid() {
        return findAll().stream()
                .filter(i -> i.getState() != InvoiceState.PAID)
                .toList();
    }

    private String clean(String text) {
        return text == null ? "" : text.replace("|", "/").replace(";", ",").replace("~", "-");
    }
}

package hospital.model.Consultation;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
// data model for a prescription written during a consultation
public class Prescription {
    private final String prescriptionId;
    private final String consultationId;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private PrescriptionStatus status;
    private final List<PrescriptionItem> items = new ArrayList<>();
    public Prescription(String prescriptionId, String consultationId, String patientId,
                        String doctorId, LocalDate date, PrescriptionStatus status) {
        this.prescriptionId = prescriptionId;
        this.consultationId = consultationId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.status = status;
    }
    public void addItem(PrescriptionItem item) {
        if (item != null) items.add(item);
    }
    public boolean isFullyDispensed() {
        if (items.isEmpty()) return false;
        for (PrescriptionItem item : items) {
            if (item.getRemainingQuantity() > 0) return false;
        }
        return true;
    }
    public String getPrescriptionId()    { return prescriptionId; }
    public String getConsultationId()    { return consultationId; }
    public String getPatientId()         { return patientId; }
    public String getDoctorId()          { return doctorId; }
    public LocalDate getDate()           { return date; }
    public PrescriptionStatus getStatus() { return status; }
    public List<PrescriptionItem> getItems() { return List.copyOf(items); }
    public void setStatus(PrescriptionStatus status) { this.status = status; }
    @Override
    public boolean equals(Object o) {
        return o instanceof Prescription p && prescriptionId.equals(p.prescriptionId);
    }
    @Override
    public int hashCode() { return prescriptionId.hashCode(); }}

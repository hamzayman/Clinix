package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Consultation.Prescription;
import hospital.model.Consultation.PrescriptionItem;
import hospital.model.Consultation.PrescriptionStatus;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionRepository extends FileRepository<Prescription> {

    public PrescriptionRepository(Path filePath) throws StorageException {
        super(filePath);   // a prescription stores only IDs, so no other repos are needed
    }

    @Override
    protected String toLine(Prescription rx) {
        StringBuilder items = new StringBuilder();
        for (PrescriptionItem item : rx.getItems()) {
            if (items.length() > 0) items.append(";");
            items.append(item.getMedicationId()).append("~")
                    .append(item.getMedicationName()).append("~")
                    .append(item.getDosage()).append("~")
                    .append(item.getFrequency()).append("~")
                    .append(item.getDurationDays()).append("~")
                    .append(item.getInstructions()).append("~")
                    .append(item.getQuantity()).append("~")
                    .append(item.getDispensedQuantity());
        }
        return rx.getPrescriptionId() + "|"
                + rx.getConsultationId() + "|"
                + rx.getPatientId() + "|"
                + rx.getDoctorId() + "|"
                + rx.getDate() + "|"
                + rx.getStatus() + "|"
                + items;
    }

    @Override
    protected Prescription fromLine(String line) throws StorageException {
        String[] p = line.split("\\|", -1);   // -1 keeps the last field even when it is empty

        Prescription rx = new Prescription(p[0], p[1], p[2], p[3],
                LocalDate.parse(p[4]), PrescriptionStatus.valueOf(p[5]));

        if (!p[6].isEmpty()) {
            for (String itemText : p[6].split(";")) {
                String[] f = itemText.split("~", -1);
                rx.addItem(new PrescriptionItem(f[0], f[1], f[2], f[3],
                        Integer.parseInt(f[4]), f[5],
                        Integer.parseInt(f[6]), Integer.parseInt(f[7])));
            }
        }
        return rx;
    }

    @Override
    protected String idOf(Prescription rx) {
        return rx.getPrescriptionId();
    }

    public List<Prescription> findPending() {
        List<Prescription> result = new ArrayList<>();
        for (Prescription rx : findAll()) {
            if (rx.getStatus() == PrescriptionStatus.PENDING
                    || rx.getStatus() == PrescriptionStatus.PARTIALLY_DISPENSED) {
                result.add(rx);
            }
        }
        return result;
    }
}
package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Consultation.Prescription;
import hospital.model.Consultation.PrescriptionItem;
import hospital.model.Consultation.PrescriptionStatus;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Line format:
 * prescriptionId|consultationId|patientId|doctorId|date|STATUS|item1;item2
 * item: medicationId,medicationName,dosage,frequency,durationDays,instructions,quantity,dispensedQuantity
 */
public class PrescriptionRepository extends FileRepository<Prescription> {

    public PrescriptionRepository() throws StorageException {
        this(Paths.get("data", "prescriptions.txt"));
    }

    public PrescriptionRepository(Path file) throws StorageException {
        super(file);
    }

    @Override
    protected String idOf(Prescription p) {
        return p.getPrescriptionId();
    }

    @Override
    protected String toLine(Prescription p) {
        String items = p.getItems().stream()
                .map(this::itemToLine)
                .collect(Collectors.joining(";"));

        return String.join("|",
                p.getPrescriptionId(),
                p.getConsultationId(),
                p.getPatientId(),
                p.getDoctorId(),
                p.getDate().toString(),
                p.getStatus().name(),
                items
        );
    }

    @Override
    protected Prescription fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 7) {
            throw new StorageException("Corrupted prescription record: " + line, null);
        }

        try {
            Prescription p = new Prescription(
                    f[0],
                    f[1],
                    f[2],
                    f[3],
                    LocalDate.parse(f[4]),
                    PrescriptionStatus.valueOf(f[5])
            );

            if (!f[6].isBlank()) {
                for (String itemStr : f[6].split(";")) {
                    p.addItem(itemFromLine(itemStr));
                }
            }

            return p;
        } catch (RuntimeException e) {
            throw new StorageException("Corrupted prescription record: " + line, e);
        }
    }

    private String itemToLine(PrescriptionItem item) {
        return String.join(",",
                item.getMedicationId(),
                item.getMedicationName(),
                item.getDosage(),
                item.getFrequency(),
                String.valueOf(item.getDurationDays()),
                item.getInstructions() == null ? "" : item.getInstructions(),
                String.valueOf(item.getQuantity()),
                String.valueOf(item.getDispensedQuantity())
        );
    }

    private PrescriptionItem itemFromLine(String s) {
        String[] f = s.split(",", -1);
        if (f.length != 8) {
            throw new IllegalArgumentException("Bad prescription item: " + s);
        }

        return new PrescriptionItem(
                f[0],
                f[1],
                f[2],
                f[3],
                Integer.parseInt(f[4]),
                f[5],
                Integer.parseInt(f[6]),
                Integer.parseInt(f[7])
        );
    }

    public List<Prescription> findPending() {
        List<Prescription> result = new ArrayList<>();
        for (Prescription p : findAll()) {
            if (p.getStatus() == PrescriptionStatus.PENDING
                    || p.getStatus() == PrescriptionStatus.PARTIALLY_DISPENSED) {
                result.add(p);
            }
        }
        return result;
    }
}
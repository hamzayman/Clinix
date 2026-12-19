package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Consultation.Medication;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MedicationRepository extends FileRepository<Medication> {

    public MedicationRepository(Path filePath) throws StorageException {
        super(filePath);   // no other repos needed, so it can load right away
    }

    @Override
    protected String toLine(Medication m) {
        return m.getMedicationId() + "|"
                + m.getName() + "|"
                + m.getCategory() + "|"
                + m.getStock() + "|"
                + m.getReorderLevel() + "|"
                + m.getUnitPrice();
    }

    @Override
    protected Medication fromLine(String line) throws StorageException {
        String[] p = line.split("\\|");
        return new Medication(p[0], p[1], p[2],
                Integer.parseInt(p[3]),
                Integer.parseInt(p[4]),
                Double.parseDouble(p[5]));
    }

    @Override
    protected String idOf(Medication m) {
        return m.getMedicationId();
    }

    public List<Medication> findLowStock() {
        List<Medication> result = new ArrayList<>();
        for (Medication m : findAll()) {
            if (m.isLowStock()) {
                result.add(m);
            }
        }
        return result;
    }
}
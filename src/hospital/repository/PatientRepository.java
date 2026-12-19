package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Patient;
import hospital.util.IdGenerator;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

/** Line format: patientId|name|phone|address|dateOfBirth|emergencyContact|active */
public class PatientRepository extends FileRepository<Patient> {
    public PatientRepository() throws StorageException { this(Paths.get("data", "patients.txt")); }
    public PatientRepository(Path file) throws StorageException { super(file); }

    @Override protected String idOf(Patient p) { return p.getPatientId(); }

    // generates the next patient ID like P-1001
    public synchronized String nextId() {
        return IdGenerator.next("P", 1001, 4, allIds());
    }

    @Override protected String toLine(Patient p) {
        return String.join("|", p.getPatientId(), p.getName(), p.getPhone(), p.getAddress(),
                p.getDateOfBirth().toString(), p.getEmergencyContact(), String.valueOf(p.isActive()));
    }

    @Override protected Patient fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 7) throw new StorageException("Corrupted patient record: " + line, null);
        try {
            return new Patient(f[0], f[1], f[2], f[3], LocalDate.parse(f[4]), f[5], Boolean.parseBoolean(f[6]));
        } catch (DateTimeParseException e) {
            throw new StorageException("Corrupted patient record (bad date): " + line, e);
        }
    }

    /** Matches name, ID or phone (case-insensitive). Empty keyword returns everyone. */
    public List<Patient> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return findAll().stream()
                .filter(p -> k.isEmpty() || p.getName().toLowerCase().contains(k)
                        || p.getPatientId().toLowerCase().contains(k) || p.getPhone().contains(k))
                .sorted(Comparator.comparing(Patient::getPatientId))
                .toList();
    }
}
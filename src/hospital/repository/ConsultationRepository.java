package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Consultation.Consultation;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class ConsultationRepository extends FileRepository<Consultation> {

    public ConsultationRepository() throws StorageException {
        this(Paths.get("data", "consultations.txt"));
    }

    public ConsultationRepository(Path file) throws StorageException {
        super(file);
    }

    @Override
    protected String idOf(Consultation c) {
        return c.getConsultationId();
    }

    @Override
    protected String toLine(Consultation c) {
        String tests = String.join(";", c.getRequestedTests());
        return String.join("|",
                c.getConsultationId(),
                c.getAppointmentId(),
                c.getPatientId(),
                c.getDoctorId(),
                c.getDate().toString(),
                c.getSymptoms(),
                c.getBloodPressure(),
                String.valueOf(c.getHeartRate()),
                String.valueOf(c.getTemperature()),
                String.valueOf(c.getOxygen()),
                c.getDiagnosis(),
                c.getNotes(),
                String.valueOf(c.isCompleted()),
                tests
        );
    }

    @Override
    protected Consultation fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 14) {
            throw new StorageException("Corrupted consultation record: " + line, null);
        }

        try {
            Consultation c = new Consultation(
                    f[0], f[1], f[2], f[3],
                    LocalDate.parse(f[4])
            );

            c.setSymptoms(f[5]);
            c.recordVitals(f[6], Integer.parseInt(f[7]),
                    Double.parseDouble(f[8]), Integer.parseInt(f[9]));
            c.setDiagnosis(f[10]);
            c.setNotes(f[11]);

            if (Boolean.parseBoolean(f[12])) {
                c.complete();
            }

            if (!f[13].isBlank()) {
                for (String test : f[13].split(";")) {
                    c.requestTest(test);
                }
            }

            return c;
        } catch (RuntimeException e) {
            throw new StorageException("Corrupted consultation record: " + line, e);
        }
    }
}
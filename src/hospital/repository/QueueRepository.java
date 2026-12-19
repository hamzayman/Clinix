package hospital.repository;
import hospital.model.Doctor;
import hospital.model.Appointment.*;
import hospital.exception.StorageException;
import hospital.model.Queue.QueueEntry;
import hospital.model.Queue.QueuePriority;
import hospital.model.Queue.QueueStatus;
import hospital.util.IdGenerator;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

// format: token|appointmentId|priority|status|arrivalTime|calledTime
public class QueueRepository extends FileRepository<QueueEntry> {
    private final AppointmentRepository appointmentRepo;

    public QueueRepository() throws StorageException {
        this(Paths.get("data", "queue.txt"), null);
    }

    public QueueRepository(AppointmentRepository appointmentRepo) throws StorageException {
        this(Paths.get("data", "queue.txt"), appointmentRepo);
    }

    public QueueRepository(Path file, AppointmentRepository appointmentRepo) throws StorageException {
        super(file);
        this.appointmentRepo = appointmentRepo;
        // load runs in super() before appointmentRepo is set, so link appointments right after
        if (appointmentRepo != null) loadFromFile();
    }

    @Override protected String idOf(QueueEntry q) { return q.getToken(); }

    // generates the next queue token like A-001
    public synchronized String nextId() {
        return IdGenerator.next("A", 1, 3, allIds());
    }

    @Override protected String toLine(QueueEntry q) {
        String aptId = q.getAppointment() == null ? "" : q.getAppointment().getAppointmentID();
        String called = q.getCalledTime() == null ? "" : q.getCalledTime().toString();
        return String.join("|", q.getToken(), aptId, q.getPriority().name(),
                q.getStatus().name(), q.getArrivalTime().toString(), called);
    }

    @Override protected QueueEntry fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 6) throw new StorageException("Corrupted queue record: " + line, null);
        try {
            Appointment apt = (appointmentRepo == null || f[1].isBlank()) ? null : appointmentRepo.findById(f[1]);
            LocalDateTime called = f[5].isBlank() ? null : LocalDateTime.parse(f[5]);
            return new QueueEntry(f[0], apt, QueuePriority.valueOf(f[2]),
                    QueueStatus.valueOf(f[3]), LocalDateTime.parse(f[4]), called);
        } catch (RuntimeException e) {
            throw new StorageException("Corrupted queue record: " + line, e);
        }
    }

    // uses QueueEntry.compareTo (higher priority first, then earlier arrival)
    public List<QueueEntry> findByDoctor(String doctorId) {
        return findAll().stream()
                .filter(q -> q.getAppointment() != null
                        && q.getAppointment().getDoctor() != null
                        && q.getAppointment().getDoctor().getDoctorId().equals(doctorId))
                .sorted()
                .toList();
    }
}

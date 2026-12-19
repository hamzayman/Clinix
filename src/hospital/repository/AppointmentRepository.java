package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Appointment.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Line format:
 * appointmentId|patientId|doctorId|date|startTime|endTime|STATUS
 */
public class AppointmentRepository extends FileRepository<Appointment> {

    public AppointmentRepository() throws StorageException {
        this(Paths.get("data", "appointments.txt"));
    }

    public AppointmentRepository(Path file) throws StorageException {
        super(file);
    }

    @Override
    protected String idOf(Appointment a) {
        return a.getAppointmentID();
    }

    @Override
    protected String toLine(Appointment a) {
        return String.join("|",
                a.getAppointmentID(),
                a.getPatientId(),
                a.getDoctorId(),
                a.getDate().toString(),
                a.getStartTime().toString(),
                a.getEndTime().toString(),
                a.getStatus().name()
        );
    }

    @Override
    protected Appointment fromLine(String line) throws StorageException {
        String[] f = line.split("\\|", -1);
        if (f.length != 7) {
            throw new StorageException("Corrupted appointment record: " + line, null);
        }
        try {
            AppointmentStatus status = AppointmentStatus.valueOf(f[6]);
            AppointmentState state = stateFromStatus(status);

            return new Appointment(
                    f[0],
                    f[1],
                    f[2],
                    LocalDate.parse(f[3]),
                    LocalTime.parse(f[4]),
                    LocalTime.parse(f[5]),
                    state
            );
        } catch (RuntimeException e) {
            throw new StorageException("Corrupted appointment record: " + line, e);
        }
    }

    public List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date) {
        return findAll().stream()
                .filter(a -> a.getDoctorId().equals(doctorId) && a.getDate().equals(date))
                .toList();
    }

    private AppointmentState stateFromStatus(AppointmentStatus status) { //brg3 el enum value mn el text lel matching state object
        return switch (status) {
            case BOOKED -> new BookedState();
            case CHECKED_IN -> new CheckedInState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED -> new CompletedState();
            case CANCELLED -> new CancelledState();
            case NO_SHOW -> new NoShowState();
        };
    }
}
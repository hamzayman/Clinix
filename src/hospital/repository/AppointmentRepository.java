package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Appointment.*;
import hospital.model.Doctor;
import hospital.model.Patient;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRepository extends FileRepository<Appointment> {
    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;

    public AppointmentRepository(Path filePath, PatientRepository patientRepo,
                                 DoctorRepository doctorRepo) throws StorageException {
        super(filePath, false);          // don't load yet, the repos aren't set
        this.patientRepo = patientRepo;
        this.doctorRepo = doctorRepo;
        loadFromFile();                  // now it is safe to load
    }

    @Override
    protected String toLine(Appointment a) {
        return a.getAppointmentID() + "|"
                + a.getPatient().getPatientId() + "|"
                + a.getDoctor().getDoctorId() + "|"
                + a.getDate() + "|"
                + a.getStartTime() + "|"
                + a.getEndTime() + "|"
                + a.getStatus();
    }

    @Override
    protected Appointment fromLine(String line) throws StorageException {
        String[] p = line.split("\\|");

        Patient patient = patientRepo.findById(p[1]);
        Doctor doctor = doctorRepo.findById(p[2]);
        if (patient == null || doctor == null) {
            throw new StorageException("Appointment " + p[0] + " has a missing patient or doctor", null);
        }

        return new Appointment(p[0],
                LocalDate.parse(p[3]), LocalTime.parse(p[4]), LocalTime.parse(p[5]),
                stateFor(AppointmentStatus.valueOf(p[6])), patient, doctor);
    }

    @Override
    protected String idOf(Appointment a) {
        return a.getAppointmentID();
    }

    private AppointmentState stateFor(AppointmentStatus status) {
        switch (status) {
            case CHECKED_IN:  return new CheckedInState();
            case IN_PROGRESS: return new InProgressState();
            case COMPLETED:   return new CompletedState();
            case CANCELLED:   return new CancelledState();
            case NO_SHOW:     return new NoShowState();
            default:          return new BookedState();
        }
    }

    public List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : findAll()) {
            if (a.getDoctor().getDoctorId().equals(doctorId) && a.getDate().equals(date)) {
                result.add(a);
            }
        }
        return result;
    }
}
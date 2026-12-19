package hospital;

import hospital.exception.InvalidStateException;
import hospital.model.Appointment.*;
import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.repository.AppointmentRepository;
import hospital.repository.DoctorRepository;
import hospital.repository.PatientRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TestAppointmentRepo {

    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    // ===== EDIT THESE TWO METHODS TO MATCH YOUR CONSTRUCTORS =====
    static Patient makePatient() {
        return new Patient("P-1", "Test Patient", "0100000001", "Alexandria",
                LocalDate.of(2000, 1, 1), "0100000002", true);
    }
    static Doctor makeDoctor() {
        return new Doctor("D-1", "Test Doctor", "0100000003", "Alexandria",
                LocalDate.of(1985, 5, 5), "Cardiology", 300.0, 30);
    }
    // =============================================================

    public static void main(String[] args) throws Exception {
        Path patientPath = Path.of("data/test-patients.txt");
        Path doctorPath  = Path.of("data/test-doctors.txt");
        Path apptPath    = Path.of("data/test-appointments.txt");

        // start clean
        Files.deleteIfExists(patientPath);
        Files.deleteIfExists(doctorPath);
        Files.deleteIfExists(apptPath);

        PatientRepository patientRepo = new PatientRepository(patientPath);
        DoctorRepository doctorRepo = new DoctorRepository(doctorPath);
        AppointmentRepository repo = new AppointmentRepository(apptPath, patientRepo, doctorRepo);

        Patient patient = makePatient();
        Doctor doctor = makeDoctor();
        patientRepo.save(patient);
        doctorRepo.save(doctor);

        String doctorId = doctor.getDoctorId();
        LocalDate date = LocalDate.of(2026, 12, 20);

        // ---- save ----
        Appointment a = new Appointment("A-1", date,
                LocalTime.of(10, 30), LocalTime.of(11, 0),
                new BookedState(), patient, doctor);
        repo.save(a);

        System.out.println("\nFile content:");
        for (String line : Files.readAllLines(apptPath)) {
            System.out.println("   " + line);
        }
        System.out.println();
        check("file has exactly 1 line", Files.readAllLines(apptPath).size() == 1);

        // ---- load with a NEW repository on the same file ----
        AppointmentRepository repo2 = new AppointmentRepository(apptPath, patientRepo, doctorRepo);
        Appointment loaded = repo2.findById("A-1");

        check("loaded appointment is not null", loaded != null);
        check("id matches", loaded.getAppointmentID().equals("A-1"));
        check("date matches", loaded.getDate().equals(date));
        check("start time matches", loaded.getStartTime().equals(LocalTime.of(10, 30)));
        check("end time matches", loaded.getEndTime().equals(LocalTime.of(11, 0)));
        check("status is BOOKED", loaded.getStatus() == AppointmentStatus.BOOKED);
        check("patient matches", loaded.getPatient().getPatientId().equals(patient.getPatientId()));
        check("doctor matches", loaded.getDoctor().getDoctorId().equals(doctorId));

        // ---- change state, save, reload ----
        loaded.checkIn();
        check("status is CHECKED_IN after checkIn()", loaded.getStatus() == AppointmentStatus.CHECKED_IN);
        repo2.save(loaded);

        AppointmentRepository repo3 = new AppointmentRepository(apptPath, patientRepo, doctorRepo);
        Appointment reloaded = repo3.findById("A-1");
        check("status still CHECKED_IN after reload", reloaded.getStatus() == AppointmentStatus.CHECKED_IN);
        check("save replaced, not duplicated", repo3.findAll().size() == 1);

        // ---- extra method and bad cases ----
        List<Appointment> found = repo3.findByDoctorAndDate(doctorId, date);
        check("findByDoctorAndDate finds it", found.size() == 1);
        check("wrong doctor returns empty", repo3.findByDoctorAndDate("NO-SUCH-DOCTOR", date).isEmpty());
        check("wrong date returns empty", repo3.findByDoctorAndDate(doctorId, date.plusDays(1)).isEmpty());
        check("findById of missing id is null", repo3.findById("does-not-exist") == null);

        boolean threw = false;
        try {
            reloaded.checkIn();   // already CHECKED_IN, so this must fail
        } catch (InvalidStateException e) {
            threw = true;
        }
        check("second checkIn() throws InvalidStateException", threw);

        // ---- delete ----
        repo3.delete("A-1");
        AppointmentRepository repo4 = new AppointmentRepository(apptPath, patientRepo, doctorRepo);
        check("delete removes it from the file", repo4.findAll().isEmpty());

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
    }
}
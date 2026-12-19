package hospital;

import hospital.exception.InvalidStateException;
import hospital.model.Appointment.*;
import hospital.repository.AppointmentRepository;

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

    public static void main(String[] args) throws Exception {
        Path apptPath = Path.of("data/test-appointments.txt");
        Files.deleteIfExists(apptPath);   // start clean

        AppointmentRepository repo = new AppointmentRepository(apptPath);

        String patientId = "P-1";
        String doctorId = "D-1";
        LocalDate date = LocalDate.of(2026, 12, 20);

        // ---- save ----
        Appointment a = new Appointment("A-1", patientId, doctorId, date,
                LocalTime.of(10, 30), LocalTime.of(11, 0), new BookedState());
        repo.save(a);

        System.out.println("\nFile content:");
        for (String line : Files.readAllLines(apptPath)) {
            System.out.println("   " + line);
        }
        System.out.println();
        check("file has exactly 1 line", Files.readAllLines(apptPath).size() == 1);

        // ---- load with a NEW repository on the same file ----
        AppointmentRepository repo2 = new AppointmentRepository(apptPath);
        Appointment loaded = repo2.findById("A-1");

        check("loaded appointment is not null", loaded != null);
        check("id matches", loaded.getAppointmentID().equals("A-1"));
        check("patient id matches", loaded.getPatientId().equals(patientId));
        check("doctor id matches", loaded.getDoctorId().equals(doctorId));
        check("date matches", loaded.getDate().equals(date));
        check("start time matches", loaded.getStartTime().equals(LocalTime.of(10, 30)));
        check("end time matches", loaded.getEndTime().equals(LocalTime.of(11, 0)));
        check("status is BOOKED", loaded.getStatus() == AppointmentStatus.BOOKED);

        // ---- change state, save, reload ----
        loaded.checkIn();
        check("status is CHECKED_IN after checkIn()", loaded.getStatus() == AppointmentStatus.CHECKED_IN);
        repo2.save(loaded);

        AppointmentRepository repo3 = new AppointmentRepository(apptPath);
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
        AppointmentRepository repo4 = new AppointmentRepository(apptPath);
        check("delete removes it from the file", repo4.findAll().isEmpty());

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
    }
}
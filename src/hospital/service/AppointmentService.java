package hospital.service;

import hospital.exception.*;
import hospital.model.*;
import hospital.model.Appointment.Appointment;
import hospital.model.Appointment.AppointmentState;
import hospital.model.Appointment.BookedState;
import hospital.repository.AppointmentRepository;
import hospital.repository.DoctorRepository;
import hospital.repository.PatientRepository;
import hospital.security.Permission;
import hospital.util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AppointmentService extends BaseService {

    private final AppointmentRepository appointmentRepo;
    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;

    public AppointmentService(AppointmentRepository appointmentRepo,
                              PatientRepository patientRepo,
                              DoctorRepository doctorRepo) {
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.doctorRepo = doctorRepo;
    }

    // 1. Book a new appointment (validate patient and doctor)
    public synchronized Appointment bookAppointment(User user, String patientId,
                                                    String doctorId, LocalDate date,
                                                    LocalTime startTime)
            throws HospitalException {

        requirePermission(user, Permission.BOOK_APPOINTMENT);

        Patient patient = patientRepo.findById(patientId);
        if (patient == null)
            throw new EntityNotFoundException("Patient", patientId);
        if (!patient.isActive())
            throw new InvalidInputException("patientId", "Patient is inactive.");

        Doctor doctor = doctorRepo.findById(doctorId);
        if (doctor == null)
            throw new EntityNotFoundException("Doctor", doctorId);
        if (!doctor.isActive())
            throw new InvalidInputException("doctorId", "Doctor is inactive.");

        LocalTime endTime = startTime.plusMinutes(doctor.getAppointmentDuration());

        // Check doctor works on this day and time fits inside a shift
        boolean fits = doctor.getWorkingSchedule().stream()
                .anyMatch(s -> s.worksOn(date.getDayOfWeek())
                        && s.canFit(startTime, doctor.getAppointmentDuration()));
        if (!fits)
            throw new InvalidInputException("time",
                    "Selected time is outside the doctor's working hours.");

        // Check overlap with existing non-cancelled appointments for this doctor
        boolean overlaps = appointmentRepo.findByDoctorAndDate(doctorId, date).stream()
                .anyMatch(a -> overlaps(a, startTime, endTime));
        if (overlaps)
            throw new InvalidInputException("time",
                    "This time slot is already booked.");

        String appointmentId = IdGenerator.next(
                "A", 1001, 4,
                appointmentRepo.findAll().stream()
                        .map(Appointment::getAppointmentID)
                        .toList());

        Appointment appointment = new Appointment(
                appointmentId, patientId, doctorId,
                date, startTime, endTime,
                new BookedState());

        appointmentRepo.save(appointment);
        return appointment;
    }

    // 2. Cancel an appointment
    public synchronized void cancelAppointment(User user, String appointmentId)
            throws HospitalException {

        requirePermission(user, Permission.BOOK_APPOINTMENT);

        Appointment a = requireExisting(appointmentId);
        a.cancel();                    // State pattern handles invalid states
        appointmentRepo.save(a);
    }

    // 3. Check in a patient (arrived at clinic)
    public synchronized void checkIn(User user, String appointmentId)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_QUEUE);

        Appointment a = requireExisting(appointmentId);
        a.checkIn();                   // BOOKED -> CHECKED_IN
        appointmentRepo.save(a);
    }

    // 4. Reschedule (cancel + rebook)
    public synchronized Appointment reschedule(User user, String appointmentId,
                                               LocalDate newDate, LocalTime newStart)
            throws HospitalException {

        requirePermission(user, Permission.BOOK_APPOINTMENT);

        Appointment old = requireExisting(appointmentId);
        String doctorId = old.getDoctorId();
        String patientId = old.getPatientId();

        old.cancel();
        appointmentRepo.save(old);

        return bookAppointment(user, patientId, doctorId, newDate, newStart);
    }

    // 5. List appointments for a doctor on a date (schedule view)
    public List<Appointment> getDoctorSchedule(User user, String doctorId, LocalDate date)
            throws UnauthorizedException {

        requireAnyPermission(user, Permission.VIEW_SCHEDULE, Permission.BOOK_APPOINTMENT);
        return appointmentRepo.findByDoctorAndDate(doctorId, date);
    }

    // 6. List appointments for a patient
    public List<Appointment> getPatientAppointments(User user, String patientId)
            throws UnauthorizedException {

        requireAnyPermission(user,
                Permission.VIEW_MEDICAL_HISTORY,
                Permission.BOOK_APPOINTMENT);

        return appointmentRepo.findAll().stream()
                .filter(a -> a.getPatientId().equals(patientId))
                .toList();
    }

    // -------- Helpers --------

    private Appointment requireExisting(String id) throws EntityNotFoundException {
        Appointment a = appointmentRepo.findById(id);
        if (a == null)
            throw new EntityNotFoundException("Appointment", id);
        return a;
    }

    private boolean overlaps(Appointment existing, LocalTime newStart, LocalTime newEnd) {
        // ignore cancelled / no-show
        String status = existing.getStatus().name();
        if (status.equals("CANCELLED") || status.equals("NO_SHOW"))
            return false;
        return existing.getStartTime().isBefore(newEnd)
                && newStart.isBefore(existing.getEndTime());
    }
}
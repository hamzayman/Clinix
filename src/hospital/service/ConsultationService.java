package hospital.service;

import hospital.exception.*;
import hospital.model.*;
import hospital.model.Appointment.Appointment;
import hospital.model.Consultation.Consultation;
import hospital.model.Consultation.Prescription;
import hospital.model.Consultation.PrescriptionItem;
import hospital.model.Consultation.PrescriptionStatus;
import hospital.repository.AppointmentRepository;
import hospital.repository.ConsultationRepository;
import hospital.repository.PrescriptionRepository;
import hospital.security.Permission;
import hospital.util.IdGenerator;

import java.time.LocalDate;
import java.util.List;

public class ConsultationService extends BaseService {

    private final ConsultationRepository consultationRepo;
    private final PrescriptionRepository prescriptionRepo;
    private final AppointmentRepository appointmentRepo;

    public ConsultationService(ConsultationRepository consultationRepo,
                               PrescriptionRepository prescriptionRepo,
                               AppointmentRepository appointmentRepo) {
        this.consultationRepo = consultationRepo;
        this.prescriptionRepo = prescriptionRepo;
        this.appointmentRepo = appointmentRepo;
    }

    // 1. Start consultation from a checked-in appointment
    public synchronized Consultation startConsultation(User user, String appointmentId)
            throws HospitalException {

        requirePermission(user, Permission.RECORD_CONSULTATION);

        Appointment appointment = appointmentRepo.findById(appointmentId);
        if (appointment == null)
            throw new EntityNotFoundException("Appointment", appointmentId);

        // State pattern: BOOKED -> throws; CHECKED_IN -> IN_PROGRESS
        appointment.startConsultation();
        appointmentRepo.save(appointment);

        String consultationId = IdGenerator.next(
                "C", 1001, 4,
                consultationRepo.findAll().stream()
                        .map(Consultation::getConsultationId)
                        .toList());

        Consultation consultation = new Consultation(
                consultationId,
                appointment.getAppointmentID(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                LocalDate.now());

        consultationRepo.save(consultation);
        return consultation;
    }

    // 2. Record vitals
    public synchronized void updateVitals(User user, String consultationId,
                                          String bp, int hr, double temp, int o2)
            throws HospitalException {

        requirePermission(user, Permission.RECORD_CONSULTATION);
        Consultation c = requireExisting(consultationId);
        c.recordVitals(bp, hr, temp, o2);
        consultationRepo.save(c);
    }

    // 3. Record diagnosis and notes
    public synchronized void recordDiagnosis(User user, String consultationId,
                                             String diagnosis, String notes)
            throws HospitalException {

        requirePermission(user, Permission.RECORD_CONSULTATION);
        Consultation c = requireExisting(consultationId);
        c.setDiagnosis(diagnosis);
        c.setNotes(notes);
        consultationRepo.save(c);
    }

    // 4. Request a test
    public synchronized void requestTest(User user, String consultationId, String testName)
            throws HospitalException {

        requirePermission(user, Permission.RECORD_CONSULTATION);
        Consultation c = requireExisting(consultationId);
        c.requestTest(testName);
        consultationRepo.save(c);
    }

    // 5. Prescribe medications
    public synchronized Prescription prescribe(User user, String consultationId,
                                               List<PrescriptionItem> items)
            throws HospitalException {

        requirePermission(user, Permission.RECORD_CONSULTATION);
        Consultation c = requireExisting(consultationId);

        String prescriptionId = IdGenerator.next(
                "RX", 1001, 4,
                prescriptionRepo.findAll().stream()
                        .map(Prescription::getPrescriptionId)
                        .toList());

        Prescription prescription = new Prescription(
                prescriptionId,
                c.getConsultationId(),
                c.getPatientId(),
                c.getDoctorId(),
                c.getDate(),
                PrescriptionStatus.PENDING);

        for (PrescriptionItem item : items) {
            prescription.addItem(item);
        }

        prescriptionRepo.save(prescription);
        return prescription;
    }

    // 6. Complete consultation + complete appointment
    public synchronized void completeConsultation(User user, String consultationId)
            throws HospitalException {

        requirePermission(user, Permission.RECORD_CONSULTATION);
        Consultation c = requireExisting(consultationId);

        c.complete();

        Appointment appointment = appointmentRepo.findById(c.getAppointmentId());
        if (appointment != null) {
            appointment.complete();   // IN_PROGRESS -> COMPLETED
            appointmentRepo.save(appointment);
        }

        consultationRepo.save(c);
    }

    // 7. Patient history (newest first)
    public List<Consultation> getPatientHistory(User user, String patientId)
            throws UnauthorizedException {

        requireAnyPermission(user,
                Permission.VIEW_MEDICAL_HISTORY,
                Permission.RECORD_CONSULTATION);

        return consultationRepo.findAll().stream()
                .filter(c -> c.getPatientId().equals(patientId))
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .toList();
    }

    // -------- Helper --------

    private Consultation requireExisting(String id) throws EntityNotFoundException {
        Consultation c = consultationRepo.findById(id);
        if (c == null)
            throw new EntityNotFoundException("Consultation", id);
        return c;
    }
}
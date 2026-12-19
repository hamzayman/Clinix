package hospital.service;

import hospital.exception.*;
import hospital.model.Patient;
import hospital.model.User;
import hospital.repository.PatientRepository;
import hospital.security.Permission;
import hospital.validation.PatientValidator;
import hospital.validation.ValidationResult;
import java.time.LocalDate;
import java.util.List;

/** Business rules for patients. No Swing code here, so it can be unit-tested and reused. */
public class PatientService extends BaseService {
    private final PatientRepository patientRepo;
    private final PatientValidator validator;
    // TODO (later): AppointmentRepository + InvoiceRepository for getPatientAppointments / getPatientInvoices

    public PatientService(PatientRepository patientRepo, PatientValidator validator) {
        this.patientRepo = patientRepo;
        this.validator = validator;
    }

    public synchronized Patient registerPatient(User user, String name, String phone, String address,
                                                LocalDate dob, String emergencyContact) throws HospitalException {
        requirePermission(user, Permission.REGISTER_PATIENT);
        requireValid(validator.validate(name, phone, address, dob, emergencyContact));
        String n = name.trim(), ph = phone.trim();
        rejectDuplicate(null, n, ph);
        Patient p = new Patient(nextId(), n, ph, address.trim(), dob, emergencyContact.trim(), true);
        patientRepo.save(p);
        return p;
    }

    /** Replaces the stored patient that has the same ID. */
    public synchronized void updatePatient(User user, Patient patient) throws HospitalException {
        requirePermission(user, Permission.EDIT_PATIENT);
        requireValid(validator.validate(patient.getName(), patient.getPhone(), patient.getAddress(),
                patient.getDateOfBirth(), patient.getEmergencyContact()));
        requireExisting(patient.getPatientId());
        rejectDuplicate(patient.getPatientId(), patient.getName().trim(), patient.getPhone().trim());
        patientRepo.save(patient);
    }

    public synchronized void setPatientActive(User user, String patientId, boolean active) throws HospitalException {
        requirePermission(user, Permission.EDIT_PATIENT);
        Patient p = requireExisting(patientId);
        boolean old = p.isActive();
        p.setActive(active);
        try {
            patientRepo.save(p);
        } catch (StorageException e) {
            p.setActive(old); // undo, so memory matches disk
            throw e;
        }
    }

    public List<Patient> searchPatients(User user, String keyword) throws UnauthorizedException {
        requireAnyPermission(user, Permission.REGISTER_PATIENT, Permission.EDIT_PATIENT,
                Permission.VIEW_MEDICAL_HISTORY);
        return patientRepo.search(keyword);
    }

    // ---- helpers ----
    private void requireValid(ValidationResult r) throws InvalidInputException {
        if (!r.isValid()) throw new InvalidInputException(r.firstField(), r.firstMessage());
    }

    private Patient requireExisting(String id) throws EntityNotFoundException {
        Patient p = patientRepo.findById(id);
        if (p == null) throw new EntityNotFoundException("Patient", id);
        return p;
    }

    private void rejectDuplicate(String ownId, String name, String phone) throws InvalidInputException {
        boolean duplicate = patientRepo.findAll().stream().anyMatch(x ->
                !x.getPatientId().equals(ownId) && x.getPhone().equals(phone) && x.getName().equalsIgnoreCase(name));
        if (duplicate) throw new InvalidInputException(PatientValidator.PHONE,
                "A patient with the same name and phone already exists.");
    }

    private String nextId() {
        int max = patientRepo.findAll().stream()
                .map(Patient::getPatientId)
                .filter(id -> id.matches("P-\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(2)))
                .max().orElse(1000);
        return "P-" + (max + 1);
    }
}

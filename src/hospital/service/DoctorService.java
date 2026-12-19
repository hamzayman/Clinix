package hospital.service;

import hospital.exception.*;
import hospital.model.*;
import hospital.repository.DoctorRepository;
import hospital.security.Permission;
import hospital.validation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//permission --> check -->validation --> duplicate check -->repo save
public class DoctorService extends BaseService {

    private final DoctorRepository doctorRepo;
    private final DoctorValidator validator;

    public DoctorService(DoctorRepository doctorRepo, DoctorValidator validator) {
        this.doctorRepo = doctorRepo;
        this.validator = validator;
    }

    public synchronized Doctor addDoctor(
            User user, String name, String phone,
            String address, LocalDate dob,
            String specialty, double fee,
            int duration, List<WorkingSchedule> schedule)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DOCTORS);

        requireValid(validator.validate(
                name, phone, address, dob,
                specialty, fee, duration, schedule));

        rejectDuplicate(null, name.trim(), phone.trim());

        Doctor doctor = new Doctor(
                nextId(), name.trim(), phone.trim(),
                address.trim(), dob, specialty.trim(),
                fee, duration);

        doctor.setWorkingSchedule(schedule);
        doctorRepo.save(doctor);

        return doctor;
    }

    public synchronized void updateDoctor(
            User user, Doctor doctor)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DOCTORS);

        requireExisting(doctor.getDoctorId());

        requireValid(validator.validate(
                doctor.getName(),
                doctor.getPhone(),
                doctor.getAddress(),
                doctor.getDateOfBirth(),
                doctor.getSpecialty(),
                doctor.getConsultationFee(),
                doctor.getAppointmentDuration(),
                doctor.getWorkingSchedule()));

        rejectDuplicate(doctor.getDoctorId(),
                doctor.getName().trim(),
                doctor.getPhone().trim());

        doctorRepo.save(doctor);
    }

    public synchronized void setDoctorActive(
            User user, String doctorId, boolean active)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DOCTORS);

        Doctor doctor = requireExisting(doctorId);
        boolean old = doctor.isActive();

        doctor.setActive(active);

        try {
            doctorRepo.save(doctor);
        } catch (StorageException e) {
            doctor.setActive(old);
            throw e;
        }
    }

    public synchronized void setWorkingSchedule(
            User user, String doctorId, List<WorkingSchedule> schedule)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DOCTORS);

        Doctor doctor = requireExisting(doctorId);

        requireValid(validator.validate(
                doctor.getName(),
                doctor.getPhone(),
                doctor.getAddress(),
                doctor.getDateOfBirth(),
                doctor.getSpecialty(),
                doctor.getConsultationFee(),
                doctor.getAppointmentDuration(),
                schedule));

        List<WorkingSchedule> old = new ArrayList<>(doctor.getWorkingSchedule());
        doctor.setWorkingSchedule(schedule);

        try {
            doctorRepo.save(doctor);
        } catch (StorageException e) {
            doctor.setWorkingSchedule(old);
            throw e;
        }
    }

    public List<Doctor> searchDoctors(User user, String keyword)
            throws UnauthorizedException {

        requireAnyPermission(user,
                Permission.MANAGE_DOCTORS,
                Permission.VIEW_SCHEDULE,
                Permission.BOOK_APPOINTMENT);

        return doctorRepo.search(keyword);
    }

    // -------- Helpers --------

    private void requireValid(ValidationResult r)
            throws InvalidInputException {

        if (!r.isValid())
            throw new InvalidInputException(
                    r.firstField(), r.firstMessage());
    }

    private Doctor requireExisting(String id)
            throws EntityNotFoundException {

        Doctor doctor = doctorRepo.findById(id);

        if (doctor == null)
            throw new EntityNotFoundException("Doctor", id);

        return doctor;
    }

    private void rejectDuplicate(
            String ownId, String name, String phone)
            throws InvalidInputException {

        boolean duplicate = doctorRepo.findAll().stream()
                .anyMatch(d ->
                        !d.getDoctorId().equals(ownId)
                                && d.getName().equalsIgnoreCase(name)
                                && d.getPhone().equals(phone));

        if (duplicate)
            throw new InvalidInputException(
                    DoctorValidator.PHONE,
                    "A doctor with the same name and phone already exists.");
    }

    private String nextId() {
        int max = doctorRepo.findAll().stream()
                .map(Doctor::getDoctorId)
                .filter(id -> id.matches("D-\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(2)))
                .max().orElse(1000);

        return "D-" + (max + 1);
    }
}
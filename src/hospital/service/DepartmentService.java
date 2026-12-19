package hospital.service;

import hospital.exception.*;
import hospital.model.*;
import hospital.repository.*;
import hospital.security.Permission;
import hospital.validation.*;

import java.util.List;

public class DepartmentService extends BaseService {

    private final DepartmentRepository departmentRepo;
    private final DoctorRepository doctorRepo;
    private final DepartmentValidator validator;

    public DepartmentService(
            DepartmentRepository departmentRepo,
            DoctorRepository doctorRepo,
            DepartmentValidator validator) {

        this.departmentRepo = departmentRepo;
        this.doctorRepo = doctorRepo;
        this.validator = validator;
    }

    public synchronized Department addDepartment(
            User user, String name)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DEPARTMENTS);

        requireValid(validator.validate(name));
        rejectDuplicate(null, name.trim());

        Department department =
                new Department(nextId(), name.trim());

        departmentRepo.save(department);

        return department;
    }

    public synchronized void updateDepartment(
            User user, String id, String name)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DEPARTMENTS);

        Department department = requireExisting(id);

        requireValid(validator.validate(name));
        rejectDuplicate(id, name.trim());

        String oldName = department.getName();
        department.setName(name.trim());

        try {
            departmentRepo.save(department);
        } catch (StorageException e) {
            department.setName(oldName);
            throw e;
        }
    }

    public synchronized void assignDepartment(
            User user, String doctorId, String departmentId)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DEPARTMENTS);

        Department department = requireExisting(departmentId);
        Doctor doctor = doctorRepo.findById(doctorId);

        if (doctor == null)
            throw new EntityNotFoundException("Doctor", doctorId);

        if (department.getDoctors().contains(doctor))
            throw new InvalidInputException(
                    "doctor", "Doctor already assigned.");

        department.addDoctor(doctor);

        try {
            departmentRepo.save(department);
        } catch (StorageException e) {
            department.removeDoctor(doctor);
            throw e;
        }
    }

    public synchronized void removeDoctor(
            User user, String departmentId, String doctorId)
            throws HospitalException {

        requirePermission(user, Permission.MANAGE_DEPARTMENTS);

        Department department = requireExisting(departmentId);

        Doctor doctor = department.getDoctors().stream()
                .filter(d -> d.getDoctorId().equals(doctorId))
                .findFirst()
                .orElseThrow(() ->
                        new EntityNotFoundException("Assigned doctor", doctorId));

        department.removeDoctor(doctor);

        try {
            departmentRepo.save(department);
        } catch (StorageException e) {
            department.addDoctor(doctor);
            throw e;
        }
    }

    public List<Doctor> getDoctorsByDepartment(String departmentId) {
        return doctorRepo.findByDepartment(departmentId);
    }

    public List<Department> searchDepartments(
            User user, String keyword)
            throws UnauthorizedException {

        requireAnyPermission(user,
                Permission.MANAGE_DEPARTMENTS,
                Permission.MANAGE_DOCTORS,
                Permission.BOOK_APPOINTMENT);

        String k = keyword == null
                ? "" : keyword.trim().toLowerCase();

        return departmentRepo.findAll().stream()
                .filter(d -> d.getName().toLowerCase().contains(k)
                        || d.getDepartmentId().toLowerCase().contains(k))
                .toList();
    }

    // -------- Helpers --------

    private Department requireExisting(String id)
            throws EntityNotFoundException {

        Department department = departmentRepo.findById(id);

        if (department == null)
            throw new EntityNotFoundException("Department", id);

        return department;
    }

    private void requireValid(ValidationResult r)
            throws InvalidInputException {

        if (!r.isValid())
            throw new InvalidInputException(
                    r.firstField(), r.firstMessage());
    }

    private void rejectDuplicate(String ownId, String name)
            throws InvalidInputException {

        boolean duplicate = departmentRepo.findAll().stream()
                .anyMatch(d ->
                        !d.getDepartmentId().equals(ownId)
                                && d.getName().equalsIgnoreCase(name));

        if (duplicate)
            throw new InvalidInputException(
                    DepartmentValidator.NAME,
                    "Department already exists.");
    }

    private String nextId() {
        int max = departmentRepo.findAll().stream()
                .map(Department::getDepartmentId)
                .filter(id -> id.matches("DEP-\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(4)))
                .max().orElse(1000);

        return "DEP-" + (max + 1);
    }
}
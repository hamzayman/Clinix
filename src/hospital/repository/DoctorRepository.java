package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Department;
import hospital.model.Doctor;
import hospital.model.WorkingSchedule;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
//write to txt,search ,read from txt
public class DoctorRepository extends FileRepository<Doctor> {

    // doctors and departments reference each other, so this is set by DepartmentRepository once it is built
    private DepartmentRepository departmentRepo;

    public DoctorRepository() throws StorageException {
        this(Paths.get("data", "doctors.txt"));
    }

    public DoctorRepository(Path file) throws StorageException {
        super(file);
    }

    @Override
    protected String idOf(Doctor d) {
        return d.getDoctorId();
    }

    @Override
    protected String toLine(Doctor d) {
        String schedule = d.getWorkingSchedule().stream()
                .map(s -> s.getDayOfWeek() + ","
                        + s.getStartTime() + ","
                        + s.getEndTime())
                .collect(Collectors.joining(";"));

        return String.join("|",
                d.getDoctorId(),
                d.getName(),
                d.getPhone(),
                d.getAddress(),
                d.getDateOfBirth().toString(),
                d.getSpecialty(),
                String.valueOf(d.getConsultationFee()),
                String.valueOf(d.getAppointmentDuration()),
                String.valueOf(d.isActive()),
                schedule);
    }

    @Override
    protected Doctor fromLine(String line)
            throws StorageException {

        String[] f = line.split("\\|", -1);

        if (f.length != 10) {
            throw new StorageException(
                    "Corrupted doctor record: " + line, null);
        }

        try {
            Doctor doctor = new Doctor(
                    f[0], f[1], f[2], f[3],
                    LocalDate.parse(f[4]),
                    f[5],
                    Double.parseDouble(f[6]),
                    Integer.parseInt(f[7])
            );

            doctor.setActive(Boolean.parseBoolean(f[8]));

            List<WorkingSchedule> schedule = new ArrayList<>();

            if (!f[9].isBlank()) {
                for (String shift : f[9].split(";")) {
                    String[] s = shift.split(",", -1);

                    schedule.add(new WorkingSchedule(
                            DayOfWeek.valueOf(s[0]),
                            LocalTime.parse(s[1]),
                            LocalTime.parse(s[2])
                    ));
                }
            }

            doctor.setWorkingSchedule(schedule);
            return doctor;

        } catch (RuntimeException e) {
            throw new StorageException(
                    "Corrupted doctor record: " + line, e);
        }
    }

    public List<Doctor> search(String keyword) {
        String k = keyword == null
                ? "" : keyword.trim().toLowerCase();

        return findAll().stream()
                .filter(d -> d.getName().toLowerCase().contains(k)
                        || d.getDoctorId().toLowerCase().contains(k)
                        || d.getSpecialty().toLowerCase().contains(k))
                .toList();
    }

    public void setDepartmentRepository(DepartmentRepository departmentRepo) {
        this.departmentRepo = departmentRepo;
    }

    public List<Doctor> findByDepartment(String departmentId) {
        if (departmentRepo == null) return List.of();

        Department department = departmentRepo.findById(departmentId);

        return department == null
                ? List.of() : List.copyOf(department.getDoctors());
    }
}
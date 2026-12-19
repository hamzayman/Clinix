package hospital.repository;

import hospital.exception.StorageException;
import hospital.model.Department;
import hospital.model.Doctor;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
//persists to department.txt
//write to txt,reads from txt and handles search
public class DepartmentRepository extends FileRepository<Department> {

    private final DoctorRepository doctorRepo;

    public DepartmentRepository(DoctorRepository doctorRepo) throws StorageException {
        this(Paths.get("data", "departments.txt"), doctorRepo);
    }

    public DepartmentRepository(Path file, DoctorRepository doctorRepo) throws StorageException {
        super(file, false);            // defer loading until doctorRepo is set
        this.doctorRepo = doctorRepo;
        loadFromFile();                // now safe: fromLine() can use doctorRepo
        doctorRepo.setDepartmentRepository(this);
    }

    @Override
    protected String idOf(Department d) {
        return d.getDepartmentId();
    }

    @Override
    protected String toLine(Department d) { //bhwl el object le one text line
        String doctorIds = d.getDoctors().stream()
                .map(Doctor::getDoctorId)
                .collect(Collectors.joining(","));

        return String.join("|",
                d.getDepartmentId(),
                d.getName(),
                doctorIds);
    }

    @Override
    protected Department fromLine(String line) throws StorageException { //brg3 el one text line to department
        String[] f = line.split("\\|", -1);

        if (f.length != 3) { //law el line mafehosh 3 fields -->throw exception
            throw new StorageException(
                    "Corrupted department record: " + line, null);
        }

        Department department = new Department(f[0], f[1]);

        if (!f[2].isBlank()) {
            for (String id : f[2].split(",")) {
                Doctor doctor = doctorRepo.findById(id);
                if (doctor == null) {
                    throw new StorageException(
                            "Doctor not found: " + id, null);
                }
                department.addDoctor(doctor);
            }
        }

        return department;
    }

    public List<Department> search(String keyword) { //filter department by keyword
        String k = keyword == null
                ? "" : keyword.trim().toLowerCase();

        return findAll().stream()
                .filter(d -> d.getName().toLowerCase().contains(k)
                        || d.getDepartmentId().toLowerCase().contains(k))
                .toList();
    }

    public Department findByName(String name) {
        String n = name == null ? "" : name.trim();

        return findAll().stream()
                .filter(d -> d.getName().equalsIgnoreCase(n))
                .findFirst()
                .orElse(null);
    }
}
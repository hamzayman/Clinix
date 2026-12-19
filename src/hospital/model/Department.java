package hospital.model;

import java.util.ArrayList;
import java.util.List;

public class Department {
    private final String departmentId;
    private String name;
    private final List<Doctor> doctors = new ArrayList<>();   // aggregation: doctors exist without it

    public Department(String departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
    }

    public void addDoctor(Doctor d) {
        if (d != null && !doctors.contains(d)) doctors.add(d);   // needs Doctor.equals on doctorId
    }

    public void removeDoctor(Doctor d) { doctors.remove(d); }

    public String getDepartmentId()  { return departmentId; }
    public String getName()          { return name; }
    public void setName(String name) { this.name = name; }
    public List<Doctor> getDoctors() { return List.copyOf(doctors); }

    @Override
    public boolean equals(Object o) {
        return o instanceof Department d && departmentId.equals(d.departmentId);
    }
    @Override
    public int hashCode() { return departmentId.hashCode(); }
}
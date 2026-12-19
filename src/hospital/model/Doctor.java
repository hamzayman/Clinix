package hospital.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import hospital.exception.InvalidInputException;

public class Doctor extends Person {
    private final String doctorId;
    private String specialty;
    private double consultationFee;
    private int appointmentDuration;      // minutes
    private boolean active;
    private final List<WorkingSchedule> schedule = new ArrayList<>();   // composition

    public Doctor(String doctorId, String name, String phone, String address,
                  LocalDate dateOfBirth, String specialty,
                  double consultationFee, int appointmentDuration) {
        super(name, phone, address, dateOfBirth);
        this.doctorId = doctorId;
        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.appointmentDuration = appointmentDuration;
        this.active = true;
    }
    public String getDoctorId() {
        return doctorId;
    }
    public String getSpecialty() {
        return specialty;
    }
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }
    public int getAppointmentDuration() {
        return appointmentDuration;
    }
    public void setAppointmentDuration(int appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<WorkingSchedule> getSchedule() {
        return schedule;
    }

    public void setWorkingSchedule(List<WorkingSchedule> newSchedule) {
        schedule.clear();
        schedule.addAll(newSchedule);
    }
    public List<WorkingSchedule> getWorkingSchedule() {
        return List.copyOf(schedule);      // callers cannot modify the internal list
    }

  
    @Override
    public boolean equals(Object o) {
        return o instanceof Doctor d && doctorId.equals(d.doctorId);
    }
    @Override
    public int hashCode() { return doctorId.hashCode(); }
}

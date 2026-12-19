package hospital.model.Appointment;

import hospital.exception.InvalidStateException;
import hospital.model.Doctor;
import hospital.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String appointmentID;
    private final String patientId;
    private final String doctorId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentState state;
    private Patient patient;
    private Doctor doctor;

    public Appointment(String appointmentID, String patientId, String doctorId,
                       LocalDate date, LocalTime startTime, LocalTime endTime,
                       AppointmentState state) {
        this.appointmentID = appointmentID;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.state = state;
    }

    public String getAppointmentID() { return appointmentID; }
    public void setAppointmentID(String appointmentID) { this.appointmentID = appointmentID; }

    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public AppointmentState getState() { return state; }
    public void setState(AppointmentState state) { this.state = state; }

    public AppointmentStatus getStatus() {
        return state.getStatus();
    }

    public void checkIn() throws InvalidStateException {
        state.checkIn(this);
    }

    public void startConsultation() throws InvalidStateException {
        state.startConsultation(this);
    }

    public void complete() throws InvalidStateException {
        state.complete(this);
    }

    public void cancel() throws InvalidStateException {
        state.cancel(this);
    }

    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }

}

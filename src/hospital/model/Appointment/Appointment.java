package hospital.model.Appointment;

import hospital.exception.InvalidStateException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment  {
    private String appointmentID;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentState state;


    public Appointment(String appointmentID, LocalDate date, LocalTime startTime, LocalTime endTime, AppointmentState state) {
        this.appointmentID = appointmentID;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.state = state;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public void setAppointmentID(String appointmentID) {
        this.appointmentID = appointmentID;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public AppointmentState getState() {
        return state;
    }

    public void setState(AppointmentState state) {
        this.state = state;
    }


    public void checkIn() throws InvalidStateException {
        state.checkIn(this);
    }


    public void startConsultation(Appointment appointment) throws InvalidStateException {
        state.startConsultation(this);
    }


    public void complete(Appointment appointment) throws InvalidStateException {
        state.complete(this);
    }


    public void cancel(Appointment appointment) throws InvalidStateException {
        state.cancel(this);
    }
}

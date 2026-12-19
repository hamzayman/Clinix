package hospital.model;

import hospital.exception.InvalidStateException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
private String appointmentID ;
private LocalDate date;
private LocalTime startTime;
private LocalTime endTime;
private AppointmentStatus state;


    public Appointment(String appointmentID, LocalDate date, LocalTime startTime, LocalTime endTime, AppointmentStatus state) {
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

    public AppointmentStatus getState() {
        return state;
    }

    public void setState(AppointmentStatus state) {
        this.state = state;
    }

    public void checkIN(){
        if(getState() == AppointmentStatus.BOOKED){
            setState (AppointmentStatus.CHECKED_IN);
        } else if(getState() == AppointmentStatus.CHECKED_IN){
            System.out.println("Already Checked IN !");
        }else {
            System.out.println("Invalid Operation!!");
        }
    }
    public void startConsult(){
        if(getState() == AppointmentStatus.CHECKED_IN){
            setState(AppointmentStatus.IN_PROGRESS);
        }else if (getState() == AppointmentStatus.BOOKED){
            System.out.println("Please Check In first !!");
        }
            else if (getState() == AppointmentStatus.IN_PROGRESS){
                System.out.println("Appointment is already in Progress !!");
            }
        }




    }






package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public interface AppointmentState {
     AppointmentStatus getStatus();
     void checkIn(Appointment appointment) throws InvalidStateException;
     void startConsultation(Appointment appointment) throws InvalidStateException;
     void complete(Appointment appointment) throws InvalidStateException;
     void cancel(Appointment appointment) throws InvalidStateException;
}
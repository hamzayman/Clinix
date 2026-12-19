package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public interface AppointmentState {

     void checkIn(Appointment appointment) throws InvalidStateException;

     void startConsultation(Appointment appointment) throws InvalidStateException;

     void complete(Appointment appointment) throws InvalidStateException;

     void cancel(Appointment appointment) throws InvalidStateException;

     AppointmentStatus getStatus();
}

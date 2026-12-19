package hospital.model;

public interface AppointmentState {
     void checkIN();
     void startConsult(Appointment a);
     void complete(Appointment a);
     void cancel (Appointment a);
     void markNoShow(Appointment a);
     AppointmentStatus getStatus();
}

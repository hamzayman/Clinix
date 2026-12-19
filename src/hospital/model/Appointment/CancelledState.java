package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public class CancelledState implements AppointmentState{
    @Override
    public void checkIn(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot Check In : Appointment is Cancelled !!"
        );
    }

    @Override
    public void startConsultation(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Invalid Operation : Appointment is Cancelled !!"
        );
    }

    @Override
    public void complete(Appointment appointment) throws InvalidStateException {

        throw new InvalidStateException(
                "Cannot Complete Appointment : Appointment is Cancelled !!"
        );
    }

    @Override
    public void cancel(Appointment appointment) throws InvalidStateException {

        throw new InvalidStateException(
                "Cannot Cancel : Appointment Is Already Cancelled !!"
        );
    }
    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }

}

package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public class CompletedState implements AppointmentState{
    @Override
    public void checkIn(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot Check In : Appointment already Completed !!"
        );

    }

    @Override
    public void startConsultation(Appointment appointment) throws InvalidStateException {

        throw new InvalidStateException(
                "Invalid Operation : Appointment already Completed !!"
        );

    }

    @Override
    public void complete(Appointment appointment) throws InvalidStateException {

        throw new InvalidStateException(
                "Cannot Complete Appointment : Appointment already Completed !!"
        );
    }

    @Override
    public void cancel(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot Cancel Appointment : Appointment already Completed !!"
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.COMPLETED;
    }

}

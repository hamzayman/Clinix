package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public class BookedState implements AppointmentState {

    @Override
    public void checkIn(Appointment appointment) {
        appointment.setState(new CheckedInState());
    }

    @Override
    public void startConsultation(Appointment appointment)throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot Start Appointment : Appointment must be checked in first."
        );
    }

    @Override
    public void complete(Appointment appointment)
            throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot Complete Appointment : Appointment must Be In Progress !!"
        );
    }

    @Override
    public void cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.BOOKED;
    }

}
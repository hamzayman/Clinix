package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public class InProgressState implements AppointmentState{

    @Override
    public void checkIn(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Invalid Operation : Appointment Is In Completed !!"
        );
    }

    @Override
    public void startConsultation(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Invalid Operation : Appointment Is In Completed !!"
        );
    }

    @Override
    public void complete(Appointment appointment) throws InvalidStateException {

            appointment.setState(new CompletedState());
    }

    @Override
    public void cancel(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Invalid Operation : Appointment Is In progress !!"
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.IN_PROGRESS;
    }
}

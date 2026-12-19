
package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public class NoShowState implements AppointmentState {

    @Override
    public void checkIn(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot check in an appointment marked as no-show."
        );
    }

    @Override
    public void startConsultation(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot start consultation for a no-show appointment."
        );
    }

    @Override
    public void complete(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot complete a no-show appointment."
        );
    }

    @Override
    public void cancel(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot cancel an appointment already marked as no-show."
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.NO_SHOW;
    }
}

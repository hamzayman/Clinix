
package hospital.model.Appointment;

import hospital.exception.InvalidStateException;

public class CheckedInState implements AppointmentState {

    @Override
    public void checkIn(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Appointment is already checked in."
        );
    }

    @Override
    public void startConsultation(Appointment appointment) {
        appointment.setState(new InProgressState());
    }

    @Override
    public void complete(Appointment appointment) throws InvalidStateException {
        throw new InvalidStateException(
                "Cannot complete an appointment before starting consultation."
        );
    }

    @Override
    public void cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CHECKED_IN;
    }
}

package hospital.exception;

import hospital.model.Appointment.*;
// when an appointment cannot move to the requested status (like cancelling a completed one)
public class InvalidStateTransitionException extends HospitalException {
    private final AppointmentStatus currentStatus;
    private final String attemptedAction;
    public InvalidStateTransitionException(AppointmentStatus currentStatus, String attemptedAction) {
        super("Cannot " + attemptedAction + " while appointment is " + currentStatus + ".");
        this.currentStatus = currentStatus;
        this.attemptedAction = attemptedAction;
    }
    public AppointmentStatus getCurrentStatus() { return currentStatus; }
    public String getAttemptedAction()          { return attemptedAction; }
}

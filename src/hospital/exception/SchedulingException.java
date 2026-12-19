package hospital.exception;
// when booking or rescheduling fails (outside working hours or slot already taken)
public class SchedulingException extends HospitalException {
    public SchedulingException(String message) { super(message); }
}

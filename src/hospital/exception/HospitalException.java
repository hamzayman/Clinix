package hospital.exception;

/** Base class of every application-specific checked exception. */
public abstract class HospitalException extends Exception {
    public HospitalException(String message) { super(message); }
    public HospitalException(String message, Throwable cause) { super(message, cause); }
}

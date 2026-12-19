package hospital.exception;

public class InvalidInputException extends HospitalException {
    private final String fieldName;

    public InvalidInputException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }
    public String getFieldName() { return fieldName; }
}

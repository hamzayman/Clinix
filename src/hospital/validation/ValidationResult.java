package hospital.validation;

import java.util.LinkedHashMap;
import java.util.Map;

/** Field name -> error message. Lets the GUI show every problem at once. */
public class ValidationResult {
    private final Map<String, String> errors = new LinkedHashMap<>();

    public void add(String field, String message) {
        errors.put(field, message);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public String firstField() {
        return errors.keySet().iterator().next();
    }

    public String firstMessage() {
        return errors.values().iterator().next();
    }
}

package hospital.validation;

import java.util.regex.Pattern;

public class DepartmentValidator {
    public static final String NAME = "name";
    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} &'-]{3,40}");

    public ValidationResult validate(String name) {
        ValidationResult r = new ValidationResult();
        if (name == null || !NAME_PATTERN.matcher(name.trim()).matches())
            r.add(NAME, "Department name must be 3-40 letters (spaces, & ' - allowed).");
        return r;
    }
}
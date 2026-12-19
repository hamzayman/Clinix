package hospital.validation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.regex.Pattern;

//be ekhtsar bshof law el data de acceptable wala
/**
 * All patient rules live here, so the GUI and the service apply exactly the
 * same checks (SRP, DRY).
 */
public class PatientValidator {
    public static final String NAME = "name", PHONE = "phone", ADDRESS = "address",
            DOB = "dateOfBirth", EMERGENCY = "emergencyContact";

    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} .'-]{3,60}"); //ay language w spaces allowed charac from 3 to 60
    private static final Pattern PHONE_PATTERN = Pattern.compile("01[0125]\\d{8}"); //must start with 01 and sec one is 0,1,2,5 and 8 more digits
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd") //pattern
            .withResolverStyle(ResolverStyle.STRICT);

    public ValidationResult validate(String name, String phone, String address, LocalDate dob, String emergency) {
        ValidationResult r = new ValidationResult();
        if (name == null || !NAME_PATTERN.matcher(name.trim()).matches())
            r.add(NAME, "Name must be 3-60 letters (spaces, . ' - allowed).");
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches())
            r.add(PHONE, "Phone must be 11 digits, e.g. 01012345678.");
        if (address == null || address.trim().length() < 5 || address.trim().length() > 120 || address.contains("|"))
            r.add(ADDRESS, "Address must be 5-120 characters and cannot contain '|'.");
        if (dob == null || dob.isAfter(LocalDate.now()) || dob.isBefore(LocalDate.now().minusYears(130)))
            r.add(DOB, "Date of birth must be a real past date.");
        if (emergency == null || !PHONE_PATTERN.matcher(emergency.trim()).matches())
            r.add(EMERGENCY, "Emergency contact must be 11 digits, e.g. 01112345678.");
        else if (phone != null && emergency.trim().equals(phone.trim()))
            r.add(EMERGENCY, "Emergency contact must be different from the patient's phone.");
        return r;
    }

    /**
     * Parses yyyy-MM-dd strictly; empty Optional when the text is not a real date.
     */
    public static Optional<LocalDate> parseDate(String text) {
        try {
            return Optional.of(LocalDate.parse(text == null ? "" : text.trim(), DATE_FORMAT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}

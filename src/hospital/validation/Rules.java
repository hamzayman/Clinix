package hospital.validation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.regex.Pattern;
//this class share the common rules for upcomming classes
public final class Rules {
    private static final Pattern NAME  = Pattern.compile("[\\p{L} .'-]{3,60}");
    private static final Pattern PHONE = Pattern.compile("01[0125]\\d{8}");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private Rules() {}

    public static boolean isValidName(String s)  { return s != null && NAME.matcher(s.trim()).matches(); }
    public static boolean isValidPhone(String s) { return s != null && PHONE.matcher(s.trim()).matches(); }

    /** 5-120 chars; '|' and line breaks would corrupt the line-based data files. */
    public static boolean isValidAddress(String s) {
        if (s == null) return false;
        String t = s.trim();
        return t.length() >= 5 && t.length() <= 120 && !hasFileSeparators(s);
    }

    public static boolean hasFileSeparators(String s) {
        return s.indexOf('|') >= 0 || s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0;
    }

    public static boolean isRealPastDate(LocalDate d) {
        return d != null && !d.isAfter(LocalDate.now()) && !d.isBefore(LocalDate.now().minusYears(130));
    }

    public static Optional<LocalDate> parseDate(String text) {
        try {
            return Optional.of(LocalDate.parse(text == null ? "" : text.trim(), DATE_FORMAT));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
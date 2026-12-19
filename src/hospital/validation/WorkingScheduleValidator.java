package hospital.validation;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class WorkingScheduleValidator {
    public ValidationResult validate(DayOfWeek day, LocalTime start, LocalTime end) {
        ValidationResult r = new ValidationResult();
        if (day == null)                 r.add("day", "Choose a day");
        if (start == null)               r.add("start", "Choose a start time");
        if (end == null)                 r.add("end", "Choose an end time");
        if (start != null && end != null && !start.isBefore(end))
                                         r.add("end", "End time must be after start time");
        return r;
    }
}

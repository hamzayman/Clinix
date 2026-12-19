package hospital.validation;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import hospital.model.WorkingSchedule;

public class DoctorValidator {
    public static final String NAME = "name", PHONE = "phone", ADDRESS = "address",
            DOB = "dateOfBirth", SPECIALTY = "specialty", FEE = "consultationFee",
            DURATION = "appointmentDuration", SCHEDULE = "schedule";

    public static final int MIN_DURATION = 5, MAX_DURATION = 120;
    public static final double MAX_FEE = 100_000;
    private static final int MIN_AGE = 22;

    public ValidationResult validate(String name, String phone, String address, LocalDate dob,
                                     String specialty, double fee, int durationMinutes,
                                     List<WorkingSchedule> schedule) {
        ValidationResult r = new ValidationResult();

        if (!Rules.isValidName(name))       r.add(NAME, "Name must be 3-60 letters (spaces, . ' - allowed).");
        if (!Rules.isValidPhone(phone))     r.add(PHONE, "Phone must be 11 digits, e.g. 01012345678.");
        if (!Rules.isValidAddress(address)) r.add(ADDRESS, "Address must be 5-120 characters and cannot contain '|'.");

        if (!Rules.isRealPastDate(dob))
            r.add(DOB, "Date of birth must be a real past date.");
        else if (dob.isAfter(LocalDate.now().minusYears(MIN_AGE)))
            r.add(DOB, "Doctor must be at least " + MIN_AGE + " years old.");

        if (specialty == null || specialty.trim().length() < 3 || specialty.trim().length() > 40
                || Rules.hasFileSeparators(specialty))
            r.add(SPECIALTY, "Specialty must be 3-40 characters.");

        if (Double.isNaN(fee) || fee <= 0 || fee > MAX_FEE)
            r.add(FEE, "Fee must be between 0 and " + (int) MAX_FEE + " EGP.");

        if (durationMinutes < MIN_DURATION || durationMinutes > MAX_DURATION)
            r.add(DURATION, "Duration must be " + MIN_DURATION + "-" + MAX_DURATION + " minutes.");

        validateSchedule(schedule, durationMinutes, r);
        return r;
    }

    private void validateSchedule(List<WorkingSchedule> schedule, int duration, ValidationResult r) {
        if (schedule == null || schedule.isEmpty()) {
            r.add(SCHEDULE, "Add at least one working shift.");
            return;
        }
        for (int i = 0; i < schedule.size(); i++) {
            WorkingSchedule a = schedule.get(i);
            if (Duration.between(a.getStartTime(), a.getEndTime()).toMinutes() < duration)
                r.add(SCHEDULE, "A shift on " + a.getDayOfWeek() + " is shorter than one appointment.");
            for (int j = i + 1; j < schedule.size(); j++) {
                WorkingSchedule b = schedule.get(j);
                if (a.getDayOfWeek() == b.getDayOfWeek()
                        && a.getStartTime().isBefore(b.getEndTime())
                        && b.getStartTime().isBefore(a.getEndTime()))
                    r.add(SCHEDULE, "Two shifts overlap on " + a.getDayOfWeek() + ".");
            }
        }
    }
}
package hospital.model;


import java.time.DayOfWeek;
import java.time.LocalTime;

import hospital.*;
import hospital.exception.InvalidInputException;

public final class WorkingSchedule {
    private final DayOfWeek dayOfWeek;
    private final LocalTime startTime;
    private final LocalTime endTime;

    public WorkingSchedule(DayOfWeek day, LocalTime start, LocalTime end) {
        this.dayOfWeek = day;
        this.startTime = start;
        this.endTime = end;
    }

    public boolean worksOn(DayOfWeek day) { return dayOfWeek == day; }

    // The whole appointment must fit inside the shift, not just its start time. 
    public boolean canFit(LocalTime start, int minutes) {
        LocalTime end = start.plusMinutes(minutes);
        return end.isAfter(start)                       // guards against wrapping past midnight
                && !start.isBefore(startTime)
                && !end.isAfter(endTime);
    }

    public boolean overlaps(WorkingSchedule o) {
        return dayOfWeek == o.dayOfWeek
                && startTime.isBefore(o.endTime) && o.startTime.isBefore(endTime);
    }

    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime()   { return endTime; }
}

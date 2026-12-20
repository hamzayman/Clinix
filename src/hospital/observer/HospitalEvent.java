package hospital.observer;

import java.time.LocalDateTime;

public record HospitalEvent(
        EventType type,
        String message,
        LocalDateTime time
) {
}
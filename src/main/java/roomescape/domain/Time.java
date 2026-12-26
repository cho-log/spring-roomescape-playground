package roomescape.domain;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;

public class Time {
    private final Long id;
    private final LocalTime time;

    public Time(Long id, String time) {
        if (id == null) {
            throw new IllegalArgumentException("시간 id는 필수입니다.");
        }
        this.id = id;
        this.time = parse(time);
    }

    public static LocalTime parse(String time) {
        if (time == null || time.isBlank()) {
            throw new ReservationException(ErrorCode.MISSING_TIME);
        }
        try {
            return LocalTime.parse(time);
        } catch (DateTimeParseException exception) {
            throw new ReservationException(ErrorCode.INVALID_TIME);
        }
    }

    public Long getId() {
        return id;
    }

    public LocalTime getTime() {
        return time;
    }
}

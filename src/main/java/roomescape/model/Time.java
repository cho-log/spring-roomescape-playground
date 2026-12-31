package roomescape.model;

import java.time.LocalTime;
import roomescape.exception.InvalidTimeException;

public class Time {

    private final Long id;
    private final LocalTime time;

    public Time(Long id, LocalTime time) {
        validateNotEmpty(time);
        this.id = id;
        this.time = time;
    }

    private void validateNotEmpty(LocalTime time) {
        if (time == null) {
            throw new InvalidTimeException("시간은 비어 있을 수 없습니다.");
        }
    }

    public Time(LocalTime time) {
        this(null, time);
    }

    public Long getId() {
        return id;
    }

    public LocalTime getTime() {
        return time;
    }
}

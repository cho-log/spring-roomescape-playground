package roomescape.domain;

import roomescape.exception.InvalidTimeException;

import java.time.LocalTime;

public class Time {
    private final Long id;
    private final LocalTime time;

    private Time(Long id, LocalTime time) {
        validateTime(time);

        this.id = id;
        this.time = time;
    }

    private void validateTime(LocalTime time) {
        if (time == null) {
            throw new InvalidTimeException("시간은 비어있을 수 없습니다.");
        }
    }

    public static Time create(LocalTime time) {
        return new Time(null, time);
    }

    public static Time restore(long id, LocalTime time) {
        validateId(id);
        return new Time(id, time);
    }

    private static void validateId(long id) {
        if (id <= 0) {
            throw new InvalidTimeException("시간 ID는 양수여야 합니다.");
        }
    }

    public Long getId() {
        return id;
    }

    public LocalTime getTime() {
        return time;
    }
}

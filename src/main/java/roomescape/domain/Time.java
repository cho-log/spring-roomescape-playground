package roomescape.domain;

import roomescape.exception.InvalidReservationException;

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
            throw new InvalidReservationException("시간은 비어있을 수 없습니다.");
        }
    }

    public static Time create(LocalTime time) {
        return new Time(null, time);
    }

    public static Time restore(Long id, LocalTime time) {
        validateId(id);
        return new Time(id, time);
    }

    private static void validateId(Long id) {
        if (id <= 0) {
            throw new InvalidReservationException("예약 ID는 양수여야 합니다.");
        }
    }

    public Long getId() {
        return id;
    }

    public LocalTime getTime() {
        return time;
    }
}

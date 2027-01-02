package roomescape.domain;

import java.time.LocalTime;
import roomescape.exception.InvalidReservationException;

public class ReservationTime {
    private final Long id;
    private final LocalTime time;

    public ReservationTime(Long id, LocalTime time) {
        if (time == null) {
            throw new InvalidReservationException("시간은 필수입니다.");
        }
        this.id = id;
        this.time = time;
    }

    public ReservationTime withId(long id) {
        return new ReservationTime(id, time);
    }

    public Long getId() {
        return id;
    }

    public LocalTime getTime() {
        return time;
    }
}

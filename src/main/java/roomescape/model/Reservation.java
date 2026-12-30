package roomescape.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import roomescape.exception.InvalidReservationException;

public class Reservation {
    private final Long id;
    private final String name;
    private final LocalDate date;
    private final Time time;

    public Reservation(Long id, String name, LocalDate date, Time time) {
        validateNotEmpty(name, date, time);
        this.id = id;
        this.name = name;
        this.date = date;
        this.time = time;
    }

    public Reservation(String name, LocalDate date, Time time) {
        this(null, name, date, time);
    }

    private void validateNotEmpty(String name, LocalDate date, Time time) {
        if (name == null || name.isBlank() || date == null || time == null) {
            throw new InvalidReservationException("이름, 날짜, 시간은 비어 있을 수 없습니다.");
        }
    }

    public boolean isAfter(LocalDateTime now) {
        return LocalDateTime.of(date, time.getTime()).isAfter(now);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public Time getTime() {
        return time;
    }
}

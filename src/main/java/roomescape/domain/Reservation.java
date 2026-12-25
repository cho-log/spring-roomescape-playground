package roomescape.domain;

import roomescape.exception.InvalidReservationException;
import roomescape.exception.PastReservationException;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Reservation {
    private final Long id;
    private final String name;
    private final LocalDate date;
    private final Time time;

    private Reservation(Long id, String name, LocalDate date, Time time) {
        validateFields(name, date, time);

        this.id = id;
        this.name = name;
        this.date = date;
        this.time = time;
    }

    private void validateFields(String name, LocalDate date, Time time) {
        if (name == null || name.isBlank()) {
            throw new InvalidReservationException("이름은 비어있을 수 없습니다.");
        }

        if (name.length() > 255) {
            throw new InvalidReservationException("이름은 255자 이하여야 합니다.");
        }

        if (date == null) {
            throw new InvalidReservationException("날짜는 비어있을 수 없습니다.");
        }

        if (time == null) {
            throw new InvalidReservationException("시간은 비어있을 수 없습니다.");
        }
    }

    public static Reservation create(String name, LocalDate date, Time time, LocalDateTime now) {
        Reservation reservation = new Reservation(null, name, date, time);
        reservation.validateNotPast(now);
        return reservation;
    }

    private void validateNotPast(LocalDateTime now) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time.getTime());

        if (reservationDateTime.isBefore(now)) {
            throw new PastReservationException(reservationDateTime);
        }
    }

    public static Reservation restore(long id, String name, LocalDate date, Time time) {
        validateId(id);

        return new Reservation(id, name, date, time);
    }

    private static void validateId(long id) {
        if (id <= 0) {
            throw new InvalidReservationException("예약 ID는 양수여야 합니다.");
        }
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

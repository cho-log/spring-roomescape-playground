package roomescape.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;

public class ReservationDetails {
    private final String name;
    private final LocalDate date;
    private final Time time;

    public ReservationDetails(String name, String date, Time time) {
        validateRequired(name, ErrorCode.MISSING_NAME);
        validateRequired(date, ErrorCode.MISSING_DATE);
        if (time == null) {
            throw new ReservationException(ErrorCode.MISSING_TIME);
        }
        if (name.length() > 255) {
            throw new ReservationException(ErrorCode.NAME_TOO_LONG);
        }
        this.name = name;
        this.date = parseDate(date);
        this.time = time;
    }

    private void validateRequired(String value, ErrorCode errorCode) {
        if (value == null || value.isBlank()) {
            throw new ReservationException(errorCode);
        }
    }

    private LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException exception) {
            throw new ReservationException(ErrorCode.INVALID_DATE);
        }
    }

    public void validateBookableAt(LocalDateTime now) {
        if (!date.atTime(time.getTime()).isAfter(now)) {
            throw new ReservationException(ErrorCode.PAST_RESERVATION);
        }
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

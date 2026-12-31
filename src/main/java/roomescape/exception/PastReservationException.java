package roomescape.exception;

import org.springframework.http.HttpStatus;

public class PastReservationException extends RoomescapeException {
    public PastReservationException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}

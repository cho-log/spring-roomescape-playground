package roomescape.exception;

import org.springframework.http.HttpStatus;

public class InvalidReservationException extends RoomescapeException {
    public InvalidReservationException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}

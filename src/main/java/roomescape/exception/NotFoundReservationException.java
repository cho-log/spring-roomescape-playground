package roomescape.exception;

import org.springframework.http.HttpStatus;

public class NotFoundReservationException extends RoomescapeException {
    public NotFoundReservationException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}

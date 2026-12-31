package roomescape.exception;

import org.springframework.http.HttpStatus;

public class DuplicateReservationException extends RoomescapeException {
    public DuplicateReservationException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}

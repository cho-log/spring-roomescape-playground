package roomescape.exception;

import org.springframework.http.HttpStatus;

public class InvalidTimeException extends RoomescapeException {
    public InvalidTimeException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}

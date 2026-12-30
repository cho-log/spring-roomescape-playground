package roomescape.exception;

import org.springframework.http.HttpStatus;

public class NotFoundTimeException extends RoomescapeException {
    public NotFoundTimeException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}

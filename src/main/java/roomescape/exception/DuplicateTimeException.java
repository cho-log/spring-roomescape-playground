package roomescape.exception;

import org.springframework.http.HttpStatus;

public class DuplicateTimeException extends RoomescapeException {
    public DuplicateTimeException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}

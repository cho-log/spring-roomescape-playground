package roomescape.exception;

import org.springframework.http.HttpStatus;

public class TimeInUseException extends RoomescapeException {
    public TimeInUseException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}

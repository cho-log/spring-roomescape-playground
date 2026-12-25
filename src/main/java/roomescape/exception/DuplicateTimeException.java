package roomescape.exception;

import java.time.LocalTime;

public class DuplicateTimeException extends RuntimeException {
    public DuplicateTimeException(LocalTime time) {
        super("이미 예약된 시각: " + time);
    }
}

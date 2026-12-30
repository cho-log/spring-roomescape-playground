package roomescape.exception;

import java.time.LocalTime;

public class DuplicateTimeException extends RuntimeException {
    public DuplicateTimeException(LocalTime time) {
        super("이미 등록된 시각입니다: " + time);
    }
}

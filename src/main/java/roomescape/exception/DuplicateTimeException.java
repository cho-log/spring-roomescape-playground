package roomescape.exception;

public class DuplicateTimeException extends RuntimeException {
    public DuplicateTimeException() {
        super("이미 등록된 시간입니다.");
    }
}

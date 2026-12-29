package roomescape.exception;

public class NotFoundTimeException extends NotFoundException {
    public NotFoundTimeException() {
        super("존재하지 않는 시간입니다.");
    }
}

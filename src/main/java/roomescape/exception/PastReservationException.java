package roomescape.exception;

public class PastReservationException extends RuntimeException {
    public PastReservationException() {
        super("지난 날짜는 예약할 수 없습니다.");
    }
}

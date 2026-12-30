package roomescape.exception;

//TODO 12-1: 존재하지 않는 시간 처리하고 화면전환.
public class InvalidReservationTimeException extends RuntimeException {

    public InvalidReservationTimeException(Long timeId) {
        super("등록되지 않은 예약 시간입니다. id=" + timeId);
    }
}
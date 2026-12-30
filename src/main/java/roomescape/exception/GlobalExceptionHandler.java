package roomescape.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<Void> handleNotFound(
            ReservationNotFoundException e
    ){
        return ResponseEntity.notFound().build();
    }
    //TODO 12-2 : 존재하지 않는 시간 처리하고 화면 전환하기
    public ResponseEntity<Void> handleInvalidReservationTime(
            InvalidReservationTimeException e
    ){return ResponseEntity.badRequest().build();}
}


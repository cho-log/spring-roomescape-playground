package roomescape.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import roomescape.controller.dto.ErrorResponse;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(InvalidReservationException.class)
    public ResponseEntity<ErrorResponse> handleInvalidReservationException(InvalidReservationException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                             .body(new ErrorResponse("서버 내부 오류가 발생했습니다.", Map.of()));
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleReservationNotFoundException(ReservationNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(new ErrorResponse("예약을 찾을 수 없습니다.", Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();

        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse("입력값이 올바르지 않습니다.", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse("입력값이 올바르지 않습니다.", Map.of()));
    }

    @ExceptionHandler(PastReservationException.class)
    public ResponseEntity<ErrorResponse> handlePastReservationException(PastReservationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(new ErrorResponse(
                                     "지난 날짜와 시간으로 예약할 수 없습니다.", Map.of()
                             ));
    }

    @ExceptionHandler(DuplicateReservationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateReservationException(DuplicateReservationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                             .body(new ErrorResponse(
                                     "이미 예약된 날짜와 시간입니다", Map.of()
                             ));
    }

    @ExceptionHandler(DuplicateTimeException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTimeException(DuplicateTimeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                             .body(new ErrorResponse(
                                     "이미 등록된 시간입니다", Map.of()
                             ));
    }

    @ExceptionHandler(TimeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTimeNotFoundException(TimeNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(new ErrorResponse("해당 시간을 찾을 수 없습니다.", Map.of()));
    }

    @ExceptionHandler(TimeInUseException.class)
    public ResponseEntity<ErrorResponse> handleTimeInUseException(TimeInUseException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                             .body(new ErrorResponse(e.getMessage(), Map.of()));
    }

    @ExceptionHandler(InvalidTimeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTimeException(InvalidTimeException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                             .body(new ErrorResponse("서버 내부 오류가 발생했습니다.", Map.of()));
    }
}

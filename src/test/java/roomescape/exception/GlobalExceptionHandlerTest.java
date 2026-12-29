package roomescape.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import roomescape.controller.dto.ErrorResponse;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class GlobalExceptionHandlerTest {
    @Test
    void 예약_도메인_예외가_발생하면_500과_오류_응답을_반환한다() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        InvalidReservationException exception = new InvalidReservationException("이름은 비어있을 수 없습니다.");

        ResponseEntity<ErrorResponse> response = handler.handleInvalidReservationException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody())
                .isEqualTo(new ErrorResponse("서버 내부 오류가 발생했습니다.", Map.of()));
    }

    @Test
    void 시간_도메인_예외가_발생하면_500과_오류_응답을_반환한다() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        InvalidTimeException exception = new InvalidTimeException("시간은 비어있을 수 없습니다.");

        ResponseEntity<ErrorResponse> response = handler.handleInvalidTimeException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody())
                .isEqualTo(new ErrorResponse("서버 내부 오류가 발생했습니다.", Map.of()));
    }
}

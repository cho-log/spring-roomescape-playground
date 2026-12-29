package roomescape.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import roomescape.exception.InvalidReservationException;

class ReservationTest {
    private static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    private static final Time TEN_O_CLOCK = new Time(1L, LocalTime.of(10, 0));

    @Test
    void 이름이_null이면_예외가_발생한다() {
        assertThatThrownBy(() -> new Reservation(null, TOMORROW, TEN_O_CLOCK))
                .isInstanceOf(InvalidReservationException.class);
    }

    @Test
    void 이름이_비어_있으면_예외가_발생한다() {
        assertThatThrownBy(() -> new Reservation("", TOMORROW, TEN_O_CLOCK))
                .isInstanceOf(InvalidReservationException.class);
    }

    @Test
    void 이름이_비어_있으면_공백이면_발생한다() {
        assertThatThrownBy(() -> new Reservation(" ", TOMORROW, TEN_O_CLOCK))
                .isInstanceOf(InvalidReservationException.class);
    }

    @Test
    void 날짜가_null이면_예외가_발생한다() {
        assertThatThrownBy(() -> new Reservation("브라운", null, TEN_O_CLOCK))
                .isInstanceOf(InvalidReservationException.class);
    }

    @Test
    void 시간이_null이면_예외가_발생한다() {
        assertThatThrownBy(() -> new Reservation("브라운", TOMORROW, null))
                .isInstanceOf(InvalidReservationException.class);
    }

    @Test
    void 예약_시각이_현재와_같으면_예약할_수_없다() {
        Reservation reservation = new Reservation("브라운", TOMORROW, TEN_O_CLOCK);
        LocalDateTime now = LocalDateTime.of(TOMORROW, LocalTime.of(10, 0));

        assertThat(reservation.isAfter(now)).isFalse();
    }

    @Test
    void 예약_시각이_현재보다_이전이면_예약할_수_없다() {
        Reservation reservation = new Reservation("브라운", TOMORROW, TEN_O_CLOCK);
        LocalDateTime now = LocalDateTime.of(TOMORROW, LocalTime.of(10, 1));

        assertThat(reservation.isAfter(now)).isFalse();
    }

    @Test
    void 예약_시각이_현재보다_이후면_예약할_수_있다() {
        Reservation reservation = new Reservation("브라운", TOMORROW, TEN_O_CLOCK);
        LocalDateTime now = LocalDateTime.of(TOMORROW, LocalTime.of(9, 59));

        assertThat(reservation.isAfter(now)).isTrue();
    }
}

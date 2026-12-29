package roomescape.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import roomescape.exception.InvalidReservationException;

class TimeTest {

    @Test
    void 시간이_null이면_예외가_발생한다() {
        assertThatThrownBy(() -> new Time(null))
                .isInstanceOf(InvalidReservationException.class);
    }
}

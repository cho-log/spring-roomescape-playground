package roomescape.domain;

import org.junit.jupiter.api.Test;
import roomescape.exception.InvalidTimeException;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TimeTest {
    private static final LocalTime TIME = LocalTime.now();

    @Test
    void 올바른_시간으로_예약시간을_생성한다() {
        Time time = Time.create(TIME);

        assertThat(time.getTime()).isEqualTo(TIME);
    }

    @Test
    void 시간이_null이면_예외가_발생한다() {
        assertThatThrownBy(() -> Time.restore(1, null))
                .isInstanceOf(InvalidTimeException.class)
                .hasMessage("시간은 비어있을 수 없습니다.");
    }

    @Test
    void ID를_가진_기존_예약_시간을_복원한다() {
        Time time = Time.create(TIME);
        Time restoredTime = Time.restore(1, time.getTime());

        assertThat(restoredTime.getId()).isEqualTo(1L);
        assertThat(restoredTime.getTime()).isEqualTo(TIME);
    }
}

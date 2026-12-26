package roomescape.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;

class TimeTest {
    @Test
    void rejectsMissingId() {
        assertThatThrownBy(() -> new Time(null, "15:40")).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsMissingOrBlankTime(String time) {
        assertThatThrownBy(() -> Time.parse(time))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.MISSING_TIME));
    }

    @ParameterizedTest
    @ValueSource(strings = {"25:00", "15:60", "not-a-time"})
    void rejectsInvalidTime(String time) {
        assertThatThrownBy(() -> Time.parse(time))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.INVALID_TIME));
    }

    @ParameterizedTest
    @ValueSource(strings = {"15:40", "15:40:00", "15:40:00.000"})
    void normalizesEquivalentTimeRepresentations(String value) {
        assertThat(new Time(10L, value).getTime()).isEqualTo(LocalTime.of(15, 40));
    }
}

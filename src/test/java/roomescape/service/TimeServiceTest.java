package roomescape.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.dto.TimeRequest;
import roomescape.exception.DuplicateReservationException;
import roomescape.repository.TimeRepository;

@JdbcTest
class TimeServiceTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private TimeService timeService;

    @BeforeEach
    void setUp() {
        timeService = new TimeService(new TimeRepository(jdbcTemplate));
    }

    @Test
    void 이미_있는_시간을_추가하면_예외가_발생한다() {
        TimeRequest request = new TimeRequest(LocalTime.of(10, 0));
        timeService.create(request);

        assertThatThrownBy(() -> timeService.create(request))
                .isInstanceOf(DuplicateReservationException.class);
    }
}

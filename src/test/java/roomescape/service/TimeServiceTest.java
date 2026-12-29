package roomescape.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.TimeInUseException;
import roomescape.model.Reservation;
import roomescape.model.Time;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

@JdbcTest
class TimeServiceTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private ReservationRepository reservationRepository;
    private TimeService timeService;

    @BeforeEach
    void setUp() {
        reservationRepository = new ReservationRepository(jdbcTemplate);
        timeService = new TimeService(new TimeRepository(jdbcTemplate), reservationRepository);
    }

    @Test
    void 이미_있는_시간을_추가하면_예외가_발생한다() {
        LocalTime tenOClock = LocalTime.of(10, 0);
        timeService.create(tenOClock);

        assertThatThrownBy(() -> timeService.create(tenOClock))
                .isInstanceOf(DuplicateReservationException.class);
    }

    @Test
    void 예약이_있는_시간을_삭제하면_예외가_발생한다() {
        Time time = timeService.create(LocalTime.of(10, 0));
        reservationRepository.save(new Reservation("브라운", LocalDate.now().plusDays(1), time));

        assertThatThrownBy(() -> timeService.delete(time.getId()))
                .isInstanceOf(TimeInUseException.class);
    }
}

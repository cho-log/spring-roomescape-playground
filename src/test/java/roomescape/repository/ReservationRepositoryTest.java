package roomescape.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.domain.Reservation;
import roomescape.domain.Time;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.ReservationNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@Import({ReservationRepository.class, TimeRepository.class})
public class ReservationRepositoryTest {
    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TimeRepository timeRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final LocalDateTime NOW = LocalDateTime.now();

    @Test
    void 존재하지_않는_예약을_삭제하면_예외가_발생한다() {
        assertThatThrownBy(() -> reservationRepository.deleteById(Long.MAX_VALUE))
                .isInstanceOf(ReservationNotFoundException.class)
                .hasMessage("존재하지 않는 예약입니다. id: " + Long.MAX_VALUE);
    }

    @Test
    void 중복된_예약을_저장하면_예외가_발생한다() {
        LocalDate date = LocalDate.now().plusDays(1);

        Time time = timeRepository.save(
                Time.create(LocalTime.of(10, 0))
        );

        reservationRepository.save(
                Reservation.create("brown", date, time, NOW)
        );

        assertThatThrownBy(() ->
                    reservationRepository.save(
                            Reservation.create("brown2", date, time, NOW)
                    )
        ).isInstanceOf(DuplicateReservationException.class)
         .hasMessage("이미 예약된 시각: " + LocalDateTime.of(date, time.getTime()));
    }

    @Test
    void 유효하지_않은_날짜는_저장할_수_없다() {
        Time time =  Time.restore(1, LocalTime.now());

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO reservation (name, date, time) VALUES (?, ?, ?)",
                "brown",
                "2099-02-31",
                time
        )).isInstanceOf(DataAccessException.class);
    }

    @Test
    void 존재하지_않는_예약_시간으로_예약을_저장할_수_없다() {
        Time time = Time.restore(Long.MAX_VALUE, LocalTime.of(10, 0));

        Reservation reservation = Reservation.create(
                "brown",
                LocalDate.now().plusDays(1),
                time,
                NOW
        );

        assertThatThrownBy(() -> reservationRepository.save(reservation))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

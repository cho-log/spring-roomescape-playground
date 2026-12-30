package roomescape.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.domain.Time;
import roomescape.exception.DuplicateTimeException;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@Import(TimeRepository.class)
public class TimeRepositoryTest {
    @Autowired
    private TimeRepository timeRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 유효하지_않은_시간은_저장할_수_없다() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO time (time) VALUES (?)",
                "26:00"
        )).isInstanceOf(DataAccessException.class);
    }

    @Test
    void 중복된_예약_시간을_저장하면_예외가_발생한다() {
        timeRepository.save(Time.create(LocalTime.of(10, 0)));

        assertThatThrownBy(() ->
                timeRepository.save(Time.create(LocalTime.of(10, 0))))
                .isInstanceOf(DuplicateTimeException.class);
    }

    @Test
    void 존재하지_않는_예약_시간을_삭제하면_0을_반환한다() {
        assertThat(timeRepository.deleteById(Long.MAX_VALUE)).isZero();
    }
}

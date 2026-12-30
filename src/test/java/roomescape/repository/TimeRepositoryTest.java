package roomescape.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.time.LocalTime;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import roomescape.domain.Time;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;

@JdbcTest
@Import(TimeRepository.class)
class TimeRepositoryTest {
    @Autowired
    private TimeRepository timeRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void generatesAnIdForEachSavedTime() {
        Time first = timeRepository.save(LocalTime.of(18, 0));
        Time second = timeRepository.save(LocalTime.of(10, 0));

        assertThat(first.getId()).isPositive();
        assertThat(second.getId()).isPositive().isNotEqualTo(first.getId());
    }

    @Test
    void findsTimesInIdOrder() {
        Time first = timeRepository.save(LocalTime.of(18, 0));
        Time second = timeRepository.save(LocalTime.of(10, 0));

        assertThat(timeRepository.findAll()).extracting(Time::getId).containsExactly(first.getId(), second.getId());
    }

    @Test
    void findsATimeById() {
        Time saved = timeRepository.save(LocalTime.of(10, 0));

        Time found = timeRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getTime()).isEqualTo(LocalTime.of(10, 0));
    }

    @Test
    void returnsEmptyWhenTheTimeDoesNotExist() {
        assertThat(timeRepository.findById(Long.MAX_VALUE)).isEmpty();
    }

    @Test
    void reportsWhetherATimeWasDeletedAndPreservesOthers() {
        Time first = timeRepository.save(LocalTime.of(10, 0));
        Time second = timeRepository.save(LocalTime.of(18, 0));
        assertThat(timeRepository.deleteById(first.getId())).isTrue();
        assertThat(timeRepository.deleteById(first.getId())).isFalse();
        assertThat(timeRepository.findAll()).extracting(Time::getId).containsExactly(second.getId());
    }

    @Test
    void rejectsDuplicateTimesUsingTheDatabaseConstraint() {
        LocalTime time = LocalTime.of(15, 40);
        timeRepository.save(time);

        assertThatThrownBy(() -> timeRepository.save(time))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DUPLICATE_TIME));
        assertThat(timeRepository.findAll()).hasSize(1);
    }

    @Test
    void doesNotTreatGeneratedIdCollisionsAsDuplicateTimes() {
        Time existing = timeRepository.save(LocalTime.of(15, 40));
        jdbcTemplate.execute("ALTER TABLE time ALTER COLUMN id RESTART WITH " + existing.getId());
        assertThatThrownBy(() -> timeRepository.save(LocalTime.of(18, 0))).isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void rejectsDeletingAReferencedTimeUntilTheReservationIsDeleted() {
        Time time = timeRepository.save(LocalTime.of(15, 40));
        jdbcTemplate.update("INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)",
                "브라운", "2023-08-05", time.getId());
        assertThatThrownBy(() -> timeRepository.deleteById(time.getId()))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(timeRepository.findById(time.getId())).isPresent();
        jdbcTemplate.update("DELETE FROM reservation WHERE time_id = ?", time.getId());
        assertThat(timeRepository.deleteById(time.getId())).isTrue();
    }

    @Test
    void treatsInvalidStoredTimesAsServerDataFailures() {
        jdbcTemplate.update("INSERT INTO time (time) VALUES (?)", "25:00");
        assertThatThrownBy(timeRepository::findAll).isInstanceOf(DataRetrievalFailureException.class);
        Long id = jdbcTemplate.queryForObject("SELECT id FROM time", Long.class);
        assertThatThrownBy(() -> timeRepository.findById(id)).isInstanceOf(DataRetrievalFailureException.class);
    }

    @Test
    void propagatesConnectionFailuresInsteadOfReturningAnEmptyList() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        SQLException failure = new SQLException("connection unavailable");
        when(dataSource.getConnection()).thenThrow(failure);
        TimeRepository failingRepository = new TimeRepository(new JdbcTemplate(dataSource));
        assertThatThrownBy(failingRepository::findAll)
                .isInstanceOf(CannotGetJdbcConnectionException.class).hasRootCause(failure);
    }
}

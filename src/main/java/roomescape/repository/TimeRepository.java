package roomescape.repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Time;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;

@Repository
public class TimeRepository {
    private static final RowMapper<Time> ROW_MAPPER = (resultSet, rowNumber) -> {
        try {
            return new Time(resultSet.getLong("id"), resultSet.getString("time"));
        } catch (ReservationException exception) {
            throw new DataRetrievalFailureException("저장된 시간 데이터가 유효하지 않습니다.", exception);
        }
    };

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert timeInsert;

    public TimeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.timeInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("time")
                .usingColumns("time")
                .usingGeneratedKeyColumns("id");
    }

    public List<Time> findAll() {
        return jdbcTemplate.query("SELECT id, time FROM time ORDER BY id", ROW_MAPPER);
    }

    public Optional<Time> findById(Long id) {
        return jdbcTemplate.query("SELECT id, time FROM time WHERE id = ?", ROW_MAPPER, id)
                .stream().findFirst();
    }

    public Time save(LocalTime time) {
        try {
            Number key = timeInsert.executeAndReturnKey(Map.of("time", time.toString()));
            return new Time(key.longValue(), time.toString());
        } catch (DuplicateKeyException exception) {
            if (existsAt(time)) {
                throw new ReservationException(ErrorCode.DUPLICATE_TIME);
            }
            throw exception;
        }
    }

    private boolean existsAt(LocalTime time) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM time WHERE time = ?)", Boolean.class, time.toString()));
    }

    public boolean deleteById(Long id) {
        try {
            return jdbcTemplate.update("DELETE FROM time WHERE id = ?", id) > 0;
        } catch (DataIntegrityViolationException exception) {
            if (isUsedByReservation(id)) {
                throw new ReservationException(ErrorCode.TIME_IN_USE);
            }
            throw exception;
        }
    }

    private boolean isUsedByReservation(Long id) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM reservation WHERE time_id = ?)", Boolean.class, id));
    }
}

package roomescape.repository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Time;
import roomescape.exception.DuplicateTimeException;
import roomescape.exception.TimeInUseException;
import roomescape.exception.TimeNotFoundException;

import javax.sql.DataSource;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class TimeRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public TimeRepository(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.simpleJdbcInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("time")
                .usingGeneratedKeyColumns("id");
    }

    public List<Time> findAll() {
        String sql = "SELECT id, time FROM time ORDER BY time ASC";

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNum) -> Time.restore(
                        resultSet.getLong("id"),
                        resultSet.getObject("time", LocalTime.class)
                )
        );
    }

    public Optional<Time> findById(long id) {
        String sql = "SELECT id, time FROM time WHERE id = ?";

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNum) -> Time.restore(
                        resultSet.getLong("id"),
                        resultSet.getObject("time", LocalTime.class)
                ),
                id
        ).stream().findFirst();
    }

    public Time save(Time time) {
        SqlParameterSource params = new BeanPropertySqlParameterSource(time);

        try {
            long id = simpleJdbcInsert.executeAndReturnKey(params).longValue();
            return Time.restore(
                    id,
                    time.getTime()
            );
        } catch (DuplicateKeyException e) {
            throw new DuplicateTimeException(time.getTime());
        }
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM time WHERE id = ?";

        try {
            int count = jdbcTemplate.update(sql, id);

            if (count == 0) {
                throw new TimeNotFoundException(id);
            }
        } catch (DataIntegrityViolationException e) {
            throw new TimeInUseException(id);
        }
    }
}

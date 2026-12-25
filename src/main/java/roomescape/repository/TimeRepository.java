package roomescape.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import roomescape.domain.Time;

import java.time.LocalTime;
import java.util.List;

@Repository
public class TimeRepository {
    private final JdbcTemplate jdbcTemplate;

    public TimeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Time> findAll() {
        String sql = "SELECT id, time FROM time";

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNum) -> Time.restore(
                        resultSet.getLong("id"),
                        resultSet.getObject("time", LocalTime.class)
                )
        );
    }
}

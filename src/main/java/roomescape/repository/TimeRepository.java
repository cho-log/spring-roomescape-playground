package roomescape.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.model.Time;

@Repository
public class TimeRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insertTime;

    public TimeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        insertTime = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("time")
                .usingGeneratedKeyColumns("id");
    }

    private RowMapper<Time> timeRowMapper() {
        return (rs, rowNum) -> new Time(
                rs.getLong("id"),
                rs.getString("time")
        );
    }

    public Time insert(String time) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("time", time);
        Long newId = insertTime.executeAndReturnKey(parameters).longValue();
        return new Time(newId, time);
    }

    public List<Time> selectAll() {
        String sql = "SELECT id, time FROM time";
        return jdbcTemplate.query(sql, timeRowMapper());
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM time WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    public Optional<Time> findById(Long id) {
        String sql = "SELECT id, time FROM time WHERE id = ?";
        return jdbcTemplate.query(sql, timeRowMapper(), id).stream().findFirst();
    }

    public boolean existsByTime(String time) {
        String sql = "SELECT EXISTS(SELECT 1 FROM time WHERE time = ?)";
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, time));
    }
}

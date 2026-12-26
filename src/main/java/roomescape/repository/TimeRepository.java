package roomescape.repository;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.domain.ReservationTime;
import roomescape.exception.NotFoundTimeException;

@Repository
public class TimeRepository {
    private final JdbcTemplate jdbcTemplate;

    public TimeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ReservationTime> findAll() {
        String sql = "SELECT id, time FROM time";
        return jdbcTemplate.query(sql, (resultSet, rowNum) -> new ReservationTime(
                resultSet.getLong("id"),
                resultSet.getObject("time", LocalTime.class)
        ));
    }

    public Optional<ReservationTime> findById(Long id) {
        String sql = "SELECT id, time FROM time WHERE id = ?";
        List<ReservationTime> times = jdbcTemplate.query(sql, (resultSet, rowNum) -> new ReservationTime(
                resultSet.getLong("id"),
                resultSet.getObject("time", LocalTime.class)
        ), id);
        return times.stream().findFirst();
    }

    public ReservationTime save(ReservationTime time) {
        String sql = "INSERT INTO time (time) VALUES (?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setObject(1, time.getTime());
            return ps;
        }, keyHolder);
        long generatedId = keyHolder.getKey().longValue();
        return time.withId(generatedId);
    }
    public void deleteById(Long id) {
        String sql = "DELETE FROM time WHERE id = ?";
        int deleted = jdbcTemplate.update(sql, id);
        if (deleted == 0) {
            throw new NotFoundTimeException("시간 ID " + id + "인 시간을 찾을 수 없습니다.");
        }
    }
}
package roomescape.repository;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import roomescape.domain.Reservation;
import roomescape.domain.Time;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.ReservationNotFoundException;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public class ReservationRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    public ReservationRepository(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        this.simpleJdbcInsert = new SimpleJdbcInsert(dataSource)
                .withTableName("reservation")
                .usingGeneratedKeyColumns("id");
    }

    public List<Reservation> findAll() {
        String sql = """
                        SELECT r.id AS reservation_id,
                               r.name,
                               r.date,
                               t.id AS time_id,
                               t.time AS time_value
                        FROM reservation AS r
                        INNER JOIN time AS t ON r.time_id = t.id
                    """;

        return jdbcTemplate.query(
                sql,
                (resultSet, rowNum) -> {
                    Time time = Time.restore(
                            resultSet.getLong("time_id"),
                            resultSet.getObject("time_value", LocalTime.class)
                    );

                    return Reservation.restore(
                            resultSet.getLong("reservation_id"),
                            resultSet.getString("name"),
                            resultSet.getObject("date", LocalDate.class),
                            time
                    );
                }
        );
    }

    public Reservation save(Reservation reservation) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", reservation.getName())
                .addValue("date", reservation.getDate())
                .addValue("time_id", reservation.getTime().getId());

        try {
            long id = simpleJdbcInsert.executeAndReturnKey(params).longValue();
            return Reservation.restore(
                    id,
                    reservation.getName(),
                    reservation.getDate(),
                    reservation.getTime()
            );
        } catch (DuplicateKeyException e) {
            throw new DuplicateReservationException(
                    reservation.getDate(),
                    reservation.getTime().getTime()
            );
        }
    }

    public void deleteById(long id) {
        String sql = "DELETE FROM reservation WHERE id = ?";
        int count = jdbcTemplate.update(sql, id);

        if (count == 0) {
            throw new ReservationNotFoundException(id);
        }
    }

    public boolean existsByTimeId(long timeId) {
        String sql = "SELECT EXISTS (SELECT 1 FROM reservation WHERE time_id = ?)";

        return jdbcTemplate.queryForObject(sql, Boolean.class, timeId);
    }
}

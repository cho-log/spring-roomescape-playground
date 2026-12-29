package roomescape.repository;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.model.Reservation;
import roomescape.model.Time;

@Repository
public class ReservationRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Reservation> reservationRowMapper = (resultSet, rowNum) -> new Reservation(
            resultSet.getLong("reservation_id"),
            resultSet.getString("name"),
            resultSet.getObject("date", LocalDate.class),
            new Time(resultSet.getLong("time_id"), resultSet.getObject("time_value", LocalTime.class))
    );

    public ReservationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Reservation save(Reservation reservation) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO reservation(name, date, time_id) VALUES (?, ?, ?)",
                    new String[]{"id"}
            );
            preparedStatement.setString(1, reservation.getName());
            preparedStatement.setObject(2, reservation.getDate());
            preparedStatement.setLong(3, reservation.getTime().getId());
            return preparedStatement;
        }, keyHolder);
        long id = keyHolder.getKey().longValue();
        return new Reservation(id, reservation.getName(), reservation.getDate(), reservation.getTime());
    }

    public boolean existsByDateAndTimeId(LocalDate date, Long timeId) {
        int count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM reservation WHERE date = ? and time_id = ?",
                Integer.class,
                date,
                timeId
        );
        return count > 0;
    }

    public List<Reservation> findAll() {
        List<Reservation> allReservations = jdbcTemplate.query(
                """
                        SELECT r.id AS reservation_id, r.name, r.date, t.id AS time_id, t.time AS time_value
                        FROM reservation AS r
                        INNER JOIN time AS t ON r.time_id = t.id
                        """,
                reservationRowMapper
        );

        return allReservations;
    }

    public Optional<Reservation> findById(long findingId) {
        return jdbcTemplate.query(
                        """
                                SELECT r.id AS reservation_id, r.name, r.date, t.id AS time_id, t.time AS time_value
                                FROM reservation AS r
                                INNER JOIN time AS t ON r.time_id = t.id
                                WHERE r.id = ?
                                """,
                        reservationRowMapper,
                        findingId
                )
                .stream()
                .findFirst();
    }

    public boolean existsByTimeId(Long timeId) {
        int count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM reservation WHERE time_id = ?",
                Integer.class,
                timeId
        );
        return count > 0;
    }

    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM reservation WHERE id = ?", id);
    }
}

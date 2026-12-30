

package roomescape.dao;

/*M8
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.model.Reservation;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class ReservationDao {
    private final JdbcTemplate jdbcTemplate;

    public ReservationDao(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    //m6
    public List<Reservation> findAll(){
        String sql = "SELECT ID, name, date, time FROM reservation";

        return jdbcTemplate.query(sql,
                (rs,rowNum) -> new Reservation(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("date"),
                        rs.getString("time")
                ));
    }

    public Reservation save(Reservation reservation){
        String sql="INSERT INTO reservation (name, date, time)"+
                "Values (?,?,?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection ->{
            PreparedStatement ps = connection.prepareStatement(
                    sql, new String[]{"id"}
            );

            ps.setString(1, reservation.getName());
            ps.setString(2, reservation.getDate());
            ps.setString(3, reservation.getTime());

            return ps;
        },keyHolder);

        Number key = keyHolder.getKey();

        if (key == null){
            throw new IllegalStateException("예약 id를 생성하지 못했습니다.");
        }

        return new Reservation(
                key.longValue(),
                reservation.getName(),
                reservation.getDate(),
                reservation.getTime()
        );
    }

    public int delete(Long id){
        String sql = "DELETE FROM reservation WHERE id = ?";
        return jdbcTemplate.update(sql,id);
    }
}

 */



import java.sql.PreparedStatement;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import roomescape.model.Reservation;
import roomescape.model.Time;

@Repository
public class ReservationDao {

    private final JdbcTemplate jdbcTemplate;

    public ReservationDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // TODO 11-1: findAll() 교체
    public List<Reservation> findAll() {
        String sql = """
                SELECT r.id AS reservation_id, r.name, r.date,
                       t.id AS time_id, t.time AS time_value
                FROM reservation r
                INNER JOIN time t ON r.time_id = t.id
                ORDER BY r.id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new Reservation(
                rs.getLong("reservation_id"),
                rs.getString("name"),
                rs.getString("date"),
                new Time(rs.getLong("time_id"), rs.getString("time_value"))
        ));
    }

    public Reservation save(Reservation reservation) {
        //TODO 11-2: sql 문 교체
        String sql = "INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id"});
            statement.setString(1, reservation.getName());
            statement.setString(2, reservation.getDate());
            //TODO 11-1: getTime() 방식 교체
            statement.setLong(3, reservation.getTime().getId());
            return statement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("예약 ID를 가져올 수 없습니다.");
        }

        return new Reservation(
                key.longValue(), reservation.getName(), reservation.getDate(), reservation.getTime());
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM reservation WHERE id = ?", id);
    }
}

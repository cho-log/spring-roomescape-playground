package roomescape.model;
/* m8
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor



public class Reservation {
    private Long id;
    private String name;
    private String date;
    private String time;



}

 */
//TODO 9: Reservation.java 교체
import lombok.Getter;

import java.util.Objects;

@Getter
public class Reservation {

    private final Long id;
    private final String name;
    private final String date;
    private final Time time;

    public Reservation(Long id, String name, String date, Time time) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.time = Objects.requireNonNull(time, "예약에는 시간이 필요합니다.");
    }

    public Reservation(String name, String date, Time time) {
        this(null, name, date, time);
    }
}

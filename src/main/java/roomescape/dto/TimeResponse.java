package roomescape.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalTime;
import java.util.List;
import roomescape.domain.ReservationTime;

public record TimeResponse(Long id, @JsonFormat(pattern = "HH:mm") LocalTime time) {
    public static TimeResponse from(ReservationTime time) {
        return new TimeResponse(time.getId(), time.getTime());
    }

    public static List<TimeResponse> fromList(List<ReservationTime> times) {
        return times.stream().map(TimeResponse::from).toList();
    }
}

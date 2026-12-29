package roomescape.dto;

import java.time.LocalTime;
import roomescape.model.Time;

public record TimeResponse(Long id, LocalTime time) {

    public static TimeResponse from(Time time) {
        return new TimeResponse(time.getId(), time.getTime());
    }
}

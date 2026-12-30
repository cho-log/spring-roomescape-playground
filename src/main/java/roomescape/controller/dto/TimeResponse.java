package roomescape.controller.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import roomescape.domain.Time;

import java.time.LocalTime;

public record TimeResponse(
        long id,
        @JsonFormat(pattern = "HH:mm")
        LocalTime time
) {
    public static TimeResponse from(Time time) {
        return new TimeResponse(
                time.getId(),
                time.getTime()
        );
    }
}

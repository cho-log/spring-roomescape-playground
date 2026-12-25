package roomescape.dto;

import java.time.LocalDate;
import roomescape.model.Reservation;
import roomescape.model.Time;

public record ReservationRequest(String name, LocalDate date, Long time) {
    public Reservation toEntity(Time time) {
        return new Reservation(name, date, time);
    }
}

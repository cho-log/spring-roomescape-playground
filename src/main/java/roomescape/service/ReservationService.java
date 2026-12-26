package roomescape.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.domain.Reservation;
import roomescape.domain.ReservationDetails;
import roomescape.domain.Time;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final TimeRepository timeRepository;
    private final Clock clock;

    public ReservationService(ReservationRepository reservationRepository, TimeRepository timeRepository, Clock clock) {
        this.reservationRepository = reservationRepository;
        this.timeRepository = timeRepository;
        this.clock = clock;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation create(String name, String date, Long timeId) {
        if (timeId == null) {
            throw new ReservationException(ErrorCode.MISSING_TIME);
        }
        if (timeId <= 0) {
            throw new ReservationException(ErrorCode.INVALID_TIME);
        }
        Time time = timeRepository.findById(timeId)
                .orElseThrow(() -> new ReservationException(ErrorCode.TIME_NOT_FOUND));
        ReservationDetails details = new ReservationDetails(name, date, time);
        details.validateBookableAt(LocalDateTime.now(clock));
        return reservationRepository.save(details);
    }

    public void deleteById(Long id) {
        if (!reservationRepository.deleteById(id)) {
            throw new ReservationException(ErrorCode.RESERVATION_NOT_FOUND);
        }
    }
}

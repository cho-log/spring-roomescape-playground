package roomescape.service;

import org.springframework.stereotype.Service;
import roomescape.domain.Time;
import roomescape.exception.TimeInUseException;
import roomescape.exception.TimeNotFoundException;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

import java.time.LocalTime;
import java.util.List;

@Service
public class TimeService {
    private final TimeRepository timeRepository;
    private final ReservationRepository reservationRepository;

    public TimeService(
            TimeRepository timeRepository,
            ReservationRepository reservationRepository
    ) {
        this.timeRepository = timeRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Time> findAll() {
        return this.timeRepository.findAll();
    }

    public Time createTime(LocalTime localTime) {
        Time time = Time.create(localTime);
        return timeRepository.save(time);
    }

    public void deleteById(long id) {
        if (reservationRepository.existsByTimeId(id)) {
            throw new TimeInUseException(id);
        }

        int deletedCount = timeRepository.deleteById(id);
        if (deletedCount == 0) {
            throw new TimeNotFoundException(id);
        }
    }
}

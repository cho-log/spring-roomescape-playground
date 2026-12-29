package roomescape.service;

import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.exception.DuplicateTimeException;
import roomescape.exception.NotFoundTimeException;
import roomescape.exception.TimeInUseException;
import roomescape.model.Time;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

@Service
public class TimeService {
    private final TimeRepository timeRepository;
    private final ReservationRepository reservationRepository;

    public TimeService(TimeRepository timeRepository, ReservationRepository reservationRepository) {
        this.timeRepository = timeRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Time> findAll() {
        return timeRepository.selectAll();
    }

    public Time create(String time) {
        if (timeRepository.existsByTime(time)) {
            throw new DuplicateTimeException();
        }
        return timeRepository.insert(time);
    }

    public void delete(long id) {
        if (reservationRepository.existsByTimeId(id)) {
            throw new TimeInUseException();
        }
        int removed = timeRepository.delete(id);
        if (removed == 0) {
            throw new NotFoundTimeException();
        }
    }
}

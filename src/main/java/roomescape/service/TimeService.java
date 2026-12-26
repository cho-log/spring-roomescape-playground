package roomescape.service;

import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.domain.Time;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;
import roomescape.repository.TimeRepository;

@Service
public class TimeService {
    private final TimeRepository timeRepository;

    public TimeService(TimeRepository timeRepository) {
        this.timeRepository = timeRepository;
    }

    public List<Time> findAll() {
        return timeRepository.findAll();
    }

    public Time create(String time) {
        return timeRepository.save(Time.parse(time));
    }

    public void deleteById(Long id) {
        if (!timeRepository.deleteById(id)) {
            throw new ReservationException(ErrorCode.TIME_NOT_FOUND);
        }
    }
}

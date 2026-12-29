package roomescape.service;

import java.time.LocalTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.NotFoundReservationException;
import roomescape.model.Time;
import roomescape.repository.TimeRepository;

@Service
public class TimeService {

    private final TimeRepository timeRepository;

    public TimeService(TimeRepository timeRepository) {
        this.timeRepository = timeRepository;
    }

    public Time create(LocalTime value) {
        Time time = new Time(value);
        if (timeRepository.existsByTime(time.getTime())) {
            throw new DuplicateReservationException("이미 존재하는 시간입니다.");
        }

        try {
            return timeRepository.save(time);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateReservationException("이미 존재하는 시간입니다.");
        }
    }

    public List<Time> findAll() {
        return timeRepository.findAll();
    }

    public void delete(Long id) {
        int deletedCount = timeRepository.deleteById(id);
        if (deletedCount == 0) {
            throw new NotFoundReservationException("시간이 존재하지 않습니다.");
        }
    }
}

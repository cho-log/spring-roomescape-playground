package roomescape.service;

import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.dto.TimeRequest;
import roomescape.dto.TimeResponse;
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

    public TimeResponse create(TimeRequest request) {
        Time time = new Time(request.time());
        if (timeRepository.existsByTime(time.getTime())) {
            throw new DuplicateReservationException("이미 존재하는 시간입니다.");
        }

        try {
            Time saved = timeRepository.save(time);
            return TimeResponse.from(saved);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateReservationException("이미 존재하는 시간입니다.");
        }
    }

    public List<TimeResponse> findAll() {
        return timeRepository.findAll().stream()
                .map(TimeResponse::from)
                .toList();
    }

    public void delete(Long id) {
        int deletedCount = timeRepository.deleteById(id);
        if (deletedCount == 0) {
            throw new NotFoundReservationException("시간이 존재하지 않습니다.");
        }
    }
}

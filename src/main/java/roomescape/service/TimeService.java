package roomescape.service;

import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.dto.TimeRequest;
import roomescape.dto.TimeResponse;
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
        Time saved = timeRepository.save(new Time(request.time()));
        return TimeResponse.from(saved);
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

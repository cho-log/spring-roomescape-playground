package roomescape.service;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.dao.TimeDao;
import roomescape.domain.Time;
import roomescape.dto.TimeRequest;
import roomescape.dto.TimeResponse;
import roomescape.exception.DuplicateTimeException;
import roomescape.exception.NotFoundTimeException;
import roomescape.exception.TimeInUseException;

@Service
public class TimeService {
    private final TimeDao timeDao;

    public TimeService(TimeDao timeDao) {
        this.timeDao = timeDao;
    }

    public TimeResponse create(TimeRequest request) {
        Time time = request.toEntity();
        try {
            Long id = timeDao.save(time);
            Time newTime = time.withId(id);
            return TimeResponse.from(newTime);
        } catch (DuplicateKeyException e) {
            throw new DuplicateTimeException();
        }
    }

    public List<TimeResponse> findAll() {
        return timeDao.findAll().stream()
                .map(TimeResponse::from)
                .toList();
    }

    public void deleteById(Long id) {
        try {
            if (timeDao.deleteById(id) == 0) {
                throw new NotFoundTimeException(id);
            }
        } catch (DataIntegrityViolationException e) {
            throw new TimeInUseException();
        }
    }
}

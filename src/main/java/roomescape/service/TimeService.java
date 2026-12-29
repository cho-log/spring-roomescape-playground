package roomescape.service;

import java.time.LocalTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.dao.TimeDao;
import roomescape.domain.Time;
import roomescape.exception.DuplicateTimeException;
import roomescape.exception.NotFoundTimeException;
import roomescape.exception.TimeInUseException;

@Service
public class TimeService {
    private final TimeDao timeDao;

    public TimeService(TimeDao timeDao) {
        this.timeDao = timeDao;
    }

    public Time create(LocalTime startAt) {
        Time time = new Time(startAt);
        try {
            Long id = timeDao.save(time);
            return time.withId(id);
        } catch (DuplicateKeyException e) {
            throw new DuplicateTimeException();
        }
    }

    public List<Time> findAll() {
        return timeDao.findAll();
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

package roomescape;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TimeService {

    private final TimeDao timeDao;

    public TimeService(TimeDao timeDao) {
        this.timeDao = timeDao;
    }

    public List<Time> findAll() {
        return timeDao.findAll();
    }

    public Time save(TimeRequest request) {
        Time time = new Time(null, request.time());
        return timeDao.save(time);
    }

    public void delete(Long id) {
        int deletedRows = timeDao.delete(id);
        if (deletedRows == 0) {
            throw new NotFoundTimeException();
        }
    }
}
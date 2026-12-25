package roomescape.service;

import org.springframework.stereotype.Service;
import roomescape.domain.Time;
import roomescape.repository.TimeRepository;

import java.time.LocalTime;
import java.util.List;

@Service
public class TimeService {
    private final TimeRepository timeRepository;

    public TimeService(TimeRepository timeRepository) {
        this.timeRepository = timeRepository;
    }

    public List<Time> findAll() {
        return this.timeRepository.findAll();
    }

    public Time createTime(LocalTime localTime) {
        Time time = Time.create(localTime);
        return timeRepository.save(time);
    }

    public void deleteById(long id) {
        this.timeRepository.deleteById(id);
    }
}

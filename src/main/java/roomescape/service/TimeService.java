package roomescape.service;

import java.time.LocalTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.exception.DuplicateReservationException;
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

    public Time create(LocalTime value) {
        Time time = new Time(value);
        if (timeRepository.existsByTime(time.getTime())) {
            throw new DuplicateTimeException("이미 존재하는 시간입니다.");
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
        if (reservationRepository.existsByTimeId(id)) {
            throw new TimeInUseException("예약이 있는 시간은 삭제할 수 없습니다.");
        }

        try {
            int deletedCount = timeRepository.deleteById(id);
            if (deletedCount == 0) {
                throw new NotFoundTimeException("시간이 존재하지 않습니다.");
            }
        } catch (DataIntegrityViolationException exception) {
            throw new TimeInUseException("예약이 있는 시간은 삭제할 수 없습니다.");
        }
    }
}

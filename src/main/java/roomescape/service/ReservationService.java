package roomescape.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.dao.ReservationDao;
import roomescape.dao.TimeDao;
import roomescape.domain.Reservation;
import roomescape.domain.Time;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.NotFoundReservationException;
import roomescape.exception.NotFoundTimeException;

@Service
public class ReservationService {
    private final ReservationDao reservationDao;
    private final TimeDao timeDao;

    public ReservationService(ReservationDao reservationDao, TimeDao timeDao) {
        this.reservationDao = reservationDao;
        this.timeDao = timeDao;
    }

    public Reservation create(String name, LocalDate date, Long timeId) {
        Time time = timeDao.findById(timeId)
                .orElseThrow(() -> new NotFoundTimeException(timeId));
        Reservation reservation = new Reservation(name, date, time);
        try {
            Long id = reservationDao.save(reservation);
            return reservation.withId(id);
        } catch (DuplicateKeyException e) {
            throw new DuplicateReservationException();
        }
    }

    public List<Reservation> findAll() {
        return reservationDao.findAll();
    }

    public Reservation findById(Long id) {
        return reservationDao.findById(id)
                .orElseThrow(() -> new NotFoundReservationException(id));
    }

    public void deleteById(Long id) {
        if (reservationDao.deleteById(id) == 0) {
            throw new NotFoundReservationException(id);
        }
    }
}

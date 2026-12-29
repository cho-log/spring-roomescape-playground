package roomescape.service;

import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.dao.ReservationDao;
import roomescape.dao.TimeDao;
import roomescape.domain.Reservation;
import roomescape.domain.Time;
import roomescape.dto.ReservationRequest;
import roomescape.dto.ReservationResponse;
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

    public ReservationResponse create(ReservationRequest request) {
        Time time = timeDao.findById(request.time())
                .orElseThrow(() -> new NotFoundTimeException(request.time()));
        Reservation reservation = request.toEntity(time);
        try {
            Long id = reservationDao.save(reservation);
            return ReservationResponse.from(reservation.withId(id));
        } catch (DuplicateKeyException e) {
            throw new DuplicateReservationException();
        }
    }

    public List<ReservationResponse> findAll() {
        return reservationDao.findAll().stream()
                .map(ReservationResponse::from)
                .toList();
    }

    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationDao.findById(id)
                .orElseThrow(() -> new NotFoundReservationException(id));
        return ReservationResponse.from(reservation);
    }

    public void deleteById(Long id) {
        if (reservationDao.deleteById(id) == 0) {
            throw new NotFoundReservationException(id);
        }
    }
}

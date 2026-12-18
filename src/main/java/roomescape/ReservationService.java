package roomescape;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationDao reservationDao;

    public ReservationService(ReservationDao reservationDao) {
        this.reservationDao = reservationDao;
    }

    public List<Reservation> findAll() {
        return reservationDao.findAll();
    }

    public Reservation save(ReservationRequest request) {
        Time time = new Time(request.timeId(), null);
        Reservation reservation = new Reservation(null, request.name(), request.date(), time);
        return reservationDao.save(reservation);
    }

    public void delete(Long id) {
        int deletedRows = reservationDao.delete(id);
        if (deletedRows == 0) {
            throw new NotFoundReservationException();
        }
    }
}
package roomescape.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.NotFoundReservationException;
import roomescape.exception.NotFoundTimeException;
import roomescape.exception.PastReservationException;
import roomescape.model.Reservation;
import roomescape.model.Time;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final TimeRepository timeRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              TimeRepository timeRepository) {
        this.reservationRepository = reservationRepository;
        this.timeRepository = timeRepository;
    }

    public List<Reservation> findAll() {
        return reservationRepository.selectAll();
    }

    public Reservation create(String name, LocalDate date, Long timeId) {
        if (date.isBefore(LocalDate.now())) {
            throw new PastReservationException();
        }
        Time time = timeRepository.findById(timeId)
                .orElseThrow(NotFoundTimeException::new);
        if (reservationRepository.existsByDateAndTimeId(date.toString(), timeId)) {
            throw new DuplicateReservationException();
        }
        Reservation reservation = new Reservation(null, name, date.toString(), time);
        return reservationRepository.insert(reservation);
    }

    public void delete(long id) {
        boolean deleted = reservationRepository.delete(id);
        if (!deleted) {
            throw new NotFoundReservationException();
        }
    }
}

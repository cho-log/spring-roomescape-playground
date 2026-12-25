package roomescape.service;

import org.springframework.stereotype.Service;
import roomescape.domain.Reservation;
import roomescape.domain.Time;
import roomescape.exception.PastReservationException;
import roomescape.exception.TimeNotFoundException;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final TimeRepository timeRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            TimeRepository timeRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.timeRepository = timeRepository;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation createReservation(String name, LocalDate date, long timeId) {
        Time time = timeRepository.findById(timeId)
                                  .orElseThrow(() -> new TimeNotFoundException(timeId));

        Reservation reservation = Reservation.create(name, date, time);

        validateReservationDateTime(date, time);

        return reservationRepository.save(reservation);
    }

    private void validateReservationDateTime(LocalDate date, Time time) {
        LocalDateTime reservationDateTime = LocalDateTime.of(date, time.getTime());
        LocalDateTime now = LocalDateTime.now();

        if (reservationDateTime.isBefore(now)) {
            throw new PastReservationException(reservationDateTime);
        }
    }

    public void deleteById(Long id) {
        reservationRepository.deleteById(id);
    }
}

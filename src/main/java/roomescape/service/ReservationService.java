package roomescape.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.InvalidReservationException;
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

    public ReservationService(ReservationRepository reservationRepository, TimeRepository timeRepository) {
        this.reservationRepository = reservationRepository;
        this.timeRepository = timeRepository;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation create(String name, LocalDate date, Long timeId) {
        if (timeId == null) {
            throw new InvalidReservationException("이름, 날짜, 시간은 비어 있을 수 없습니다.");
        }

        Time time = timeRepository.findById(timeId)
                .orElseThrow(() -> new NotFoundTimeException("시간이 존재하지 않습니다."));
        Reservation reservation = new Reservation(name, date, time);

        if (!reservation.isAfter(LocalDateTime.now())) {
            throw new PastReservationException("현재 이후의 날짜와 시간으로만 예약할 수 있습니다.");
        }

        if (reservationRepository.existsByDateAndTimeId(reservation.getDate(), time.getId())) {
            throw new DuplicateReservationException("이미 예약된 날짜와 시간입니다.");
        }

        try {
            return reservationRepository.save(reservation);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateReservationException("이미 예약된 날짜와 시간입니다.");
        }
    }

    public void delete(long id) {
        int deletedCount = reservationRepository.deleteById(id);
        if (deletedCount == 0) {
            throw new NotFoundReservationException("예약이 없습니다.");
        }
    }
}

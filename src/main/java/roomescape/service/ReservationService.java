package roomescape.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import roomescape.dto.ReservationRequest;
import roomescape.dto.ReservationResponse;
import roomescape.exception.DuplicateReservationException;
import roomescape.exception.InvalidReservationException;
import roomescape.exception.NotFoundReservationException;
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

    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll()
                .stream()
                .map(ReservationResponse::from)
                .toList();
    }

    public ReservationResponse create(ReservationRequest reservationRequest) {
        if (reservationRequest.time() == null) {
            throw new InvalidReservationException("이름, 날짜, 시간은 비어 있을 수 없습니다.");
        }

        Time time = timeRepository.findById(reservationRequest.time())
                .orElseThrow(() -> new NotFoundReservationException("시간이 존재하지 않습니다."));
        Reservation reservation = reservationRequest.toEntity(time);

        LocalTime startTime = LocalTime.parse(reservation.getTime().getTime());
        if (LocalDateTime.of(reservation.getDate(), startTime).isBefore(LocalDateTime.now())) {
            throw new PastReservationException("지난 날짜와 시간으로는 예약할 수 없습니다.");
        }

        if (reservationRepository.existsByDateAndTimeId(reservation.getDate(), time.getId())) {
            throw new DuplicateReservationException("이미 예약된 날짜와 시간입니다.");
        }

        try {
            Reservation savedReservation = reservationRepository.save(reservation);
            return ReservationResponse.from(savedReservation);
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

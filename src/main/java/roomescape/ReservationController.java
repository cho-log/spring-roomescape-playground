package roomescape;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class ReservationController {

    private final ReservationDao reservationDao;

    public ReservationController(ReservationDao reservationDao) {
        this.reservationDao = reservationDao;
    }

    @GetMapping("/reservations")
    public List<Reservation> getReservations() {
        return reservationDao.findAll();
    }

    @PostMapping("/reservations")
    public ResponseEntity<Reservation> save(@RequestBody ReservationRequest request) {
        if (request.name() == null || request.name().isBlank() ||
                request.date() == null || request.date().isBlank() ||
                request.timeId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Time time = new Time(request.timeId(), null);
        Reservation reservation = new Reservation(null, request.name(), request.date(), time);
        Reservation saved = reservationDao.save(reservation);

        return ResponseEntity
                .created(URI.create("/reservations/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        int deletedRows = reservationDao.delete(id);

        if (deletedRows == 0) {
            throw new NotFoundReservationException();
        }

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NotFoundReservationException.class)
    public ResponseEntity<Void> handleNotFound(NotFoundReservationException e) {
        return ResponseEntity.notFound().build();
    }
}

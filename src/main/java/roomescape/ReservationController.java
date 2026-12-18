package roomescape;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations")
    public List<Reservation> getReservations() {
        return reservationService.findAll();
    }

    @PostMapping("/reservations")
    public ResponseEntity<Reservation> save(@RequestBody ReservationRequest request) {
        if (request.name() == null || request.name().isBlank() ||
                request.date() == null || request.date().isBlank() ||
                request.timeId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Reservation saved = reservationService.save(request);

        return ResponseEntity
                .created(URI.create("/reservations/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NotFoundReservationException.class)
    public ResponseEntity<Void> handleNotFound(NotFoundReservationException e) {
        return ResponseEntity.notFound().build();
    }
}
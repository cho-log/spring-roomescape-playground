package roomescape;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class TimeController {

    private final TimeService timeService;

    public TimeController(TimeService timeService) {
        this.timeService = timeService;
    }

    @GetMapping("/times")
    public List<Time> getTimes() {
        return timeService.findAll();
    }

    @PostMapping("/times")
    public ResponseEntity<Time> save(@RequestBody TimeRequest request) {
        if (request.time() == null || request.time().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Time saved = timeService.save(request);

        return ResponseEntity
                .created(URI.create("/times/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/times/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        timeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NotFoundTimeException.class)
    public ResponseEntity<Void> handleNotFound(NotFoundTimeException e) {
        return ResponseEntity.notFound().build();
    }
}
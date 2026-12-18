package roomescape;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class TimeController {

    private final TimeDao timeDao;

    public TimeController(TimeDao timeDao) {
        this.timeDao = timeDao;
    }

    @GetMapping("/times")
    public List<Time> getTimes() {
        return timeDao.findAll();
    }

    @PostMapping("/times")
    public ResponseEntity<Time> save(@RequestBody TimeRequest request) {
        if (request.time() == null || request.time().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Time time = new Time(null, request.time());
        Time saved = timeDao.save(time);

        return ResponseEntity
                .created(URI.create("/times/" + saved.getId()))
                .body(saved);
    }

    @DeleteMapping("/times/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        int deletedRows = timeDao.delete(id);

        if (deletedRows == 0) {
            throw new NotFoundTimeException();
        }

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NotFoundTimeException.class)
    public ResponseEntity<Void> handleNotFound(NotFoundTimeException e) {
        return ResponseEntity.notFound().build();
    }
}
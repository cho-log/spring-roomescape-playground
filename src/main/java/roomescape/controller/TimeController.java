package roomescape.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import roomescape.domain.Time;
import roomescape.controller.dto.TimeRequest;
import roomescape.controller.dto.TimeResponse;
import roomescape.service.TimeService;

import java.net.URI;
import java.util.List;

@RestController
public class TimeController {
    private final TimeService timeService;

    public TimeController(TimeService timeService) {
        this.timeService = timeService;
    }

    @GetMapping("/times")
    public List<TimeResponse> getTimes() {
        return timeService.findAll().stream()
                          .map(TimeResponse::from).toList();
    }

    @PostMapping("/times")
    public ResponseEntity<TimeResponse> createTime(
            @Valid @RequestBody TimeRequest timeRequest
    ) {
        Time createdTime = timeService.createTime(timeRequest.time());

        return ResponseEntity.created(
                URI.create("/times/" + createdTime.getId())
        ).body(TimeResponse.from(createdTime));
    }

    @DeleteMapping("/times/{id}")
    public ResponseEntity<Void> deleteTime(@PathVariable("id") long id) {
        timeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

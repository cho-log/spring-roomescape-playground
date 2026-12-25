package roomescape.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import roomescape.dto.TimeResponse;
import roomescape.service.TimeService;

import java.util.List;

@RestController
public class TimeController {
    private final TimeService timeService;

    public TimeController(TimeService theTimeService) {
        this.timeService = theTimeService;
    }

    @GetMapping("/times")
    public List<TimeResponse> getTimes() {
        return timeService.findAll().stream()
                          .map(TimeResponse::from).toList();
    }
}

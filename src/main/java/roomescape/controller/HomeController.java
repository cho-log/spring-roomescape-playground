package roomescape.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {return "home";}

    //TODO 5-1: 화면과 API 연결하기
    @GetMapping("/time")
    public String timePage() {return "time";}
}

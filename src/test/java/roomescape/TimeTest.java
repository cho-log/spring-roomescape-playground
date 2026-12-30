package roomescape;

import static org.hamcrest.CoreMatchers.is;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class TimeTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 예약이_있는_시간을_삭제하면_예외가_발생한다() {
        jdbcTemplate.update("INSERT INTO time (time) VALUES (?)", "10:00");
        jdbcTemplate.update("INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)", "브라운", "2026-12-27", 1);

        RestAssured.given().log().all()
                .when().delete("/times/1")
                .then().log().all()
                .statusCode(409)
                .body("message", is("예약이 있는 시간은 삭제할 수 없습니다."));
    }

    @Test
    void 없는_시간을_삭제하면_예외가_발생한다() {
        RestAssured.given().log().all()
                .when().delete("/times/1")
                .then().log().all()
                .statusCode(404)
                .body("message", is("시간을 찾을 수 없습니다."));
    }

    @Test
    void 이미_등록된_시간을_추가하면_예외가_발생한다() {
        jdbcTemplate.update("INSERT INTO time (time) VALUES (?)", "10:00");

        RestAssured.given().log().all()
                .contentType(ContentType.JSON)
                .body(Map.of("time", "10:00"))
                .when().post("/times")
                .then().log().all()
                .statusCode(409)
                .body("message", is("이미 등록된 시간입니다."));
    }
}

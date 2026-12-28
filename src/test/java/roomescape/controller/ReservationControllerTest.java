package roomescape.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ReservationControllerTest {
    @Test
    void 존재하지_않는_예약을_삭제하면_404를_반환한다() {
        RestAssured.given()
                   .when().delete("/reservations/999")
                   .then().statusCode(404)
                   .body("message", is("예약을 찾을 수 없습니다."));
    }

    private long createTime() {
        return RestAssured.given()
                          .contentType(ContentType.JSON)
                          .body(Map.of("time", "10:00"))
                          .when().post("/times")
                          .then().statusCode(201)
                          .extract().jsonPath().getLong("id");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void 이름이_비어있으면_400을_반환한다(String name) {
        Map<String, String> params = new HashMap<>();
        params.put("name", name);
        params.put("date", LocalDate.now().plusDays(1).toString());
        params.put("time", String.valueOf(createTime()));

        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(params)
                   .when().post("/reservations")
                   .then().statusCode(400)
                   .body("errors.name", is("이름은 비어있을 수 없습니다."));
    }

    @Test
    void 이름이_255자를_넘으면_400을_반환한다() {
        String name = "a".repeat(256);
        Map<String, String> params = new HashMap<>();
        params.put("name", name);
        params.put("date", LocalDate.now().plusDays(1).toString());
        params.put("time", String.valueOf(createTime()));

        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(params)
                   .when().post("/reservations")
                   .then().statusCode(400)
                   .body("errors.name", is("이름은 255자 이하여야 합니다."));
    }

    @Test
    void 이름이_유니코드_공백이면_400을_반환한다() {
        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(Map.of(
                           "name", "\u2003",
                           "date", LocalDate.now().plusDays(1).toString(),
                           "time", createTime()
                   ))
                   .when().post("/reservations")
                   .then().statusCode(400)
                   .contentType(ContentType.JSON)
                   .body("message", is("이름은 비어있을 수 없습니다."));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\":null,\"date\":\"2099-11-22\",\"time\":1}",
            "{\"name\":\"홍길동\",\"date\":null,\"time\":1}",
            "{\"name\":\"홍길동\",\"date\":\"2099-11-22\",\"time\":null}"
    })
    void 필수값이_null이면_400을_반환한다(String request) {
        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(request)
                   .when().post("/reservations")
                   .then().statusCode(400)
                   .body("errors.size()", is(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\":\"홍길동\",\"date\":\"2030-02-30\",\"time\":1}",
            "{\"name\":\"홍길동\",\"date\":\"2030-11-22\",\"time\":\"25:00\"}"
    })
    void 날짜나_시간이_유효하지_않으면_400을_반환한다(String request) {
        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(request)
                   .when().post("/reservations")
                   .then().statusCode(400);
    }
}

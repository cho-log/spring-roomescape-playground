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
import static org.hamcrest.Matchers.hasItem;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class TimeControllerTest {
    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void 시간이_비어있으면_400을_반환한다(String time) {
        Map<String, String> params = new HashMap<>();
        params.put("time", time);

        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(params)
                   .when().post("/times")
                   .then().statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"time\":null}", "{}"})
    void 필수값이_없으면_400을_반환한다(String request) {
        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(request)
                   .when().post("/times")
                   .then().statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"time\":\"25:00\"}",
            "{\"time\":\"10:70\"}",
            "{\"time\":\"invalid\"}"
    })
    void 시간이_유효하지_않으면_400을_반환한다(String request) {
        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(request)
                   .when().post("/times")
                   .then().statusCode(400);
    }

    @Test
    void 중복된_예약_시간을_추가하면_409를_반환한다() {
        Map<String, String> params = new HashMap<>();
        params.put("time", "10:00");

        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(params)
                   .when().post("/times")
                   .then().statusCode(201);

        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(params)
                   .when().post("/times")
                   .then().statusCode(409);
    }

    @Test
    void 예약에서_사용_중인_시간을_삭제하면_409를_반환하고_시간을_유지한다() {
        long timeId = RestAssured.given()
                                 .contentType(ContentType.JSON)
                                 .body(Map.of("time", "10:00"))
                                 .when().post("/times")
                                 .then().statusCode(201)
                                 .extract().jsonPath().getLong("id");

        RestAssured.given()
                   .contentType(ContentType.JSON)
                   .body(Map.of(
                           "name", "브라운",
                           "date", LocalDate.now().plusDays(1).toString(),
                           "time", timeId
                   ))
                   .when().post("/reservations")
                   .then().statusCode(201);

        RestAssured.given()
                   .when().delete("/times/" + timeId)
                   .then().statusCode(409)
                   .contentType(ContentType.JSON)
                   .body("message", is("예약에서 사용 중인 시간은 삭제할 수 없습니다. id: " + timeId));

        RestAssured.given()
                   .when().get("/times")
                   .then().statusCode(200)
                   .body("id", hasItem((int) timeId));
    }

    @Test
    void 존재하지_않는_예약_시간을_삭제하면_404를_반환한다() {
        RestAssured.given()
                   .when().delete("/times/999")
                   .then().statusCode(404)
                   .body("message", is("해당 시간을 찾을 수 없습니다."));
    }
}

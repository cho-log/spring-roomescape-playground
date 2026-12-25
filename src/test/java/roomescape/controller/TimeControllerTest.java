package roomescape.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.HashMap;
import java.util.Map;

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
    void 존재하지_않는_예약_시간을_삭제하면_404를_반환한다() {
        RestAssured.given()
                   .when().delete("/times/999")
                   .then().statusCode(404);
    }
}

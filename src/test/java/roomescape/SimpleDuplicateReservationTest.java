package roomescape;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class SimpleDuplicateReservationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 같은_시간으로_동시에_예약해도_하나만_저장된다() throws Exception {
        jdbcTemplate.update("INSERT INTO time (time) VALUES (?)", "10:00");

        Map<String, String> params = Map.of("name", "브라운", "date", "2026-12-25", "time", "1");

        ExecutorService executor = Executors.newFixedThreadPool(20);
        for (int i = 0; i < 20; i++) {
            executor.submit(() -> RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body(params)
                    .post("/reservations"));
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        Integer count = jdbcTemplate.queryForObject("SELECT count(1) from reservation", Integer.class);
        assertThat(count).isEqualTo(1);
    }
}

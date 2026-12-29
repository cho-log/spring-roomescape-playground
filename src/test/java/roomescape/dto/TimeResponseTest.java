package roomescape.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class TimeResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void 시간은_시와_분만_표시한다() throws JsonProcessingException {
        TimeResponse response = new TimeResponse(1L, LocalTime.of(10, 0));

        String json = objectMapper.writeValueAsString(response);

        assertThat(json).contains("\"time\":\"10:00\"");
    }
}

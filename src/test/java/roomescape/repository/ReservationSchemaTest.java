package roomescape.repository;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.*;

@JdbcTest
class ReservationSchemaTest {
    @Autowired JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("INSERT INTO time (id, time) VALUES (?, ?)", 10L, "15:40");
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "date", "time_id"})
    void rejectsMissingRequiredValues(String column) {
        Object name = column.equals("name") ? null : "브라운";
        Object date = column.equals("date") ? null : "2023-08-05";
        Object time = column.equals("time_id") ? null : 10L;
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)", name, date, time))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsDuplicateSlotsEvenWhenInsertedDirectly() {
        jdbcTemplate.update("INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)",
                "첫번째", "2023-08-05", 10L);
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)", "두번째", "2023-08-05", 10L))
                .isInstanceOf(DuplicateKeyException.class);
    }
    @Test
    void rejectsAnUnregisteredTime() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)",
                "브라운", "2023-08-05", Long.MAX_VALUE))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void preventsDeletingATimeReferencedByAReservation() {
        jdbcTemplate.update("INSERT INTO reservation (name, date, time_id) VALUES (?, ?, ?)",
                "브라운", "2023-08-05", 10L);
        assertThatThrownBy(() -> jdbcTemplate.update("DELETE FROM time WHERE id = ?", 10L))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

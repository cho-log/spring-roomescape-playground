package roomescape.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import roomescape.domain.Reservation;
import roomescape.domain.ReservationDetails;
import roomescape.domain.Time;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {
    private final ReservationRepository repository = mock(ReservationRepository.class);
    private final TimeRepository timeRepository = mock(TimeRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2023-08-05T06:40:00Z"), ZoneId.of("Asia/Seoul"));
    private final ReservationService service = new ReservationService(repository, timeRepository, clock);

    @Test
    void rejectsPastBookingsBeforeCallingTheRepository() {
        when(timeRepository.findById(10L)).thenReturn(Optional.of(new Time(10L, "15:39")));
        assertThatThrownBy(() -> service.create("브라운", "2023-08-05", 10L))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PAST_RESERVATION));
        verifyNoInteractions(repository);
    }

    @Test
    void savesFutureBookingsUsingTheConfiguredClock() {
        Time time = new Time(10L, "15:41");
        when(timeRepository.findById(10L)).thenReturn(Optional.of(time));
        ReservationDetails details = new ReservationDetails("브라운", "2023-08-05", time);
        Reservation saved = new Reservation(42L, details);
        when(repository.save(any(ReservationDetails.class))).thenReturn(saved);
        assertThat(service.create("브라운", "2023-08-05", 10L)).isSameAs(saved);
    }

    @Test
    void rejectsAnUnregisteredTimeBeforeSaving() {
        when(timeRepository.findById(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create("브라운", "2023-08-05", 10L))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.TIME_NOT_FOUND));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsAMissingTimeBeforeQueryingTheDatabase() {
        assertThatThrownBy(() -> service.create("브라운", "2023-08-05", null))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.MISSING_TIME));
        verifyNoInteractions(repository, timeRepository);
    }

    @Test
    void reportsMissingReservationsWhenDeletionReturnsFalse() {
        when(repository.deleteById(42L)).thenReturn(false);
        assertThatThrownBy(() -> service.deleteById(42L))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.RESERVATION_NOT_FOUND));
    }

    @Test
    void deletesAnExistingReservation() {
        when(repository.deleteById(42L)).thenReturn(true);
        assertThatCode(() -> service.deleteById(42L)).doesNotThrowAnyException();
    }
}

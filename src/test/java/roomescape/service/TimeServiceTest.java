package roomescape.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import roomescape.exception.ErrorCode;
import roomescape.exception.ReservationException;
import roomescape.repository.ReservationRepository;
import roomescape.repository.TimeRepository;

class TimeServiceTest {
    private final TimeRepository timeRepository = mock(TimeRepository.class);
    private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
    private final TimeService service = new TimeService(timeRepository, reservationRepository);

    @Test
    void rejectsDeletingATimeUsedByReservations() {
        when(reservationRepository.existsByTimeId(10L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteById(10L))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.TIME_IN_USE));
        verifyNoInteractions(timeRepository);
    }

    @Test
    void deletesAnUnusedTime() {
        when(reservationRepository.existsByTimeId(10L)).thenReturn(false);
        when(timeRepository.deleteById(10L)).thenReturn(true);

        assertThatCode(() -> service.deleteById(10L)).doesNotThrowAnyException();
        verify(timeRepository).deleteById(10L);
    }

    @Test
    void reportsMissingTimesWhenDeletionReturnsFalse() {
        when(reservationRepository.existsByTimeId(10L)).thenReturn(false);
        when(timeRepository.deleteById(10L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(10L))
                .isInstanceOfSatisfying(ReservationException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.TIME_NOT_FOUND));
    }

    @Test
    void propagatesDatabaseFailuresAfterTheUsageCheck() {
        DataIntegrityViolationException failure = new DataIntegrityViolationException("외래키 제약 위반");
        when(reservationRepository.existsByTimeId(10L)).thenReturn(false);
        when(timeRepository.deleteById(10L)).thenThrow(failure);

        assertThatThrownBy(() -> service.deleteById(10L)).isSameAs(failure);
    }
}

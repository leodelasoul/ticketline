package at.ac.tuwien.sepr.groupphase.backend.customvalidatorstest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationWithOrderAndIdDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class ReservationValidatorsTest {

    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private Validator validator;
    @Autowired
    private SeatRepository seatRepository;

    @Test
    void consistentStageHasNoViolations() {
        Reservation reservation = reservationRepository.findReservationById(3L);
        ReservationMinimalDto validReservation = new ReservationMinimalDto();
        validReservation.setSeatId(reservation.getSeat().getId());
        validReservation.setPerformanceId(reservation.getPerformance().getId());
        validReservation.setStatus(reservation.getStatus());

        Set<ConstraintViolation<ReservationMinimalDto>> violations = validator.validate(validReservation);
        assertThat(violations).isEmpty();
    }

    @Test
    void inconsistentStageHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        ReservationMinimalDto invalidReservation = new ReservationMinimalDto();
        invalidReservation.setSeatId(1000L);
        invalidReservation.setPerformanceId(reservation.getPerformance().getId());
        invalidReservation.setStatus(reservation.getStatus());

        Set<ConstraintViolation<ReservationMinimalDto>> violations = validator.validate(invalidReservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("Seat and Performance have to have the same stage");
    }

    @Test
    void doubledReservationWithActiveStatusHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        ReservationMinimalDto invalidReservation = new ReservationMinimalDto();
        invalidReservation.setSeatId(reservation.getSeat().getId());
        invalidReservation.setPerformanceId(reservation.getPerformance().getId());
        invalidReservation.setStatus(reservation.getStatus());

        Set<ConstraintViolation<ReservationMinimalDto>> violations = validator.validate(invalidReservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("There cant be more than one active reservation for one seat and certain performance");
    }

    @Test
    void doubledReservationWithInactiveStatusHasNoViolations() {
        Reservation reservation = reservationRepository.findReservationById(3L);
        ReservationMinimalDto invalidReservation = new ReservationMinimalDto();
        invalidReservation.setSeatId(reservation.getSeat().getId());
        invalidReservation.setPerformanceId(reservation.getPerformance().getId());
        invalidReservation.setStatus(ReservationStatus.BOUGHT);

        Set<ConstraintViolation<ReservationMinimalDto>> violations = validator.validate(invalidReservation);
        assertThat(violations).isEmpty();
    }

    @Test
    void pickupReservationWithoutOrderHasNoViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        ReservationWithOrderAndIdDto validReservation = new ReservationWithOrderAndIdDto();
        validReservation.setId(reservation.getId());
        validReservation.setSeatId(reservation.getSeat().getId());
        validReservation.setPerformanceId(reservation.getPerformance().getId());
        validReservation.setStatus(reservation.getStatus());


        Set<ConstraintViolation<ReservationWithOrderAndIdDto>> violations = validator.validate(validReservation);
        assertThat(violations).isEmpty();
    }

    @Test
    void pickupReservationWithOrderHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        reservation.setOrder(new Order());

        ReservationWithOrderAndIdDto invalidReservation = new ReservationWithOrderAndIdDto();
        invalidReservation.setId(reservation.getId());
        invalidReservation.setSeatId(reservation.getSeat().getId());
        invalidReservation.setPerformanceId(reservation.getPerformance().getId());
        invalidReservation.setStatus(reservation.getStatus());
        invalidReservation.setOrderId(1L);

        Set<ConstraintViolation<ReservationWithOrderAndIdDto>> violations = validator.validate(invalidReservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("No order should exist for reserved tickets");
    }

    @Test
    void reservationWithNotExistingPerformanceIdHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);

        ReservationWithOrderAndIdDto invalidReservation = new ReservationWithOrderAndIdDto();
        invalidReservation.setId(reservation.getId());
        invalidReservation.setSeatId(reservation.getSeat().getId());
        invalidReservation.setPerformanceId(-1L);
        invalidReservation.setStatus(reservation.getStatus());

        Set<ConstraintViolation<ReservationWithOrderAndIdDto>> violations = validator.validate(invalidReservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("Assigned Performance needs to exist");
    }
}

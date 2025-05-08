package at.ac.tuwien.sepr.groupphase.backend.customvalidatorstest;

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

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertThat(violations).isEmpty();
    }

    @Test
    void inconsistentStageHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        reservation.setSeat(seatRepository.findSeatById(1000L));

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("Seat and Performance have to have the same stage");
    }

    @Test
    void doubledReservationWithActiveStatusHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        reservation.setId(-1L);

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("There cant be more than one active reservation for one seat and certain performance");
    }

    @Test
    void doubledReservationWithInactiveStatusHasNoViolations() {
        Reservation reservation = reservationRepository.findReservationById(3L);
        reservation.setStatus(ReservationStatus.BOUGHT);

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertThat(violations).isEmpty();
    }

    @Test
    void pickupReservationWithoutOrderHasNoViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertThat(violations).isEmpty();
    }

    @Test
    void pickupReservationWithOrderHasViolations() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        reservation.setOrder(new Order());

        Set<ConstraintViolation<Reservation>> violations = validator.validate(reservation);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).contains("No order should exist for reserved tickets");
    }
}

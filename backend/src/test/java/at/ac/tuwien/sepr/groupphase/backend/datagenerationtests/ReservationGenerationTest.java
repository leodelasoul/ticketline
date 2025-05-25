package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;


import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class ReservationGenerationTest {

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    void getAllGeneratedReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        assertThat(reservations).hasSize(1539);
    }

    @Test
    void getFirstGeneratedReservation() {
        Reservation reservation = reservationRepository.findReservationById(1L);
        assertThat(reservation.getOrder()).isNull();
        //assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PICKUP);
        assertThat(reservation.getUser().getId()).isEqualTo(1L);
        assertThat(reservation.getSeat().getId()).isEqualTo(1L);
        assertThat(reservation.getPerformance().getId()).isEqualTo(1L);
    }

    @Test
    void getSecondGeneratedReservation() {
        Reservation reservation = reservationRepository.findReservationById(2L);
        assertThat(reservation.getOrder().getId()).isEqualTo(2L);
        //assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.BOUGHT);
        assertThat(reservation.getUser().getId()).isEqualTo(1L);
        assertThat(reservation.getSeat().getId()).isEqualTo(2L);
        assertThat(reservation.getPerformance().getId()).isEqualTo(1L);
    }

    @Test
    void getThirdGeneratedReservation() {
        Reservation reservation = reservationRepository.findReservationById(3L);
        assertThat(reservation.getOrder().getId()).isEqualTo(203L);
        //assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(reservation.getUser().getId()).isEqualTo(2L);
        assertThat(reservation.getSeat().getId()).isEqualTo(4L);
        assertThat(reservation.getPerformance().getId()).isEqualTo(1L);
    }
}


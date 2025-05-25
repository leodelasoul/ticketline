package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class SeatGenerationTest {

    @Autowired
    private SeatRepository seatRepository;

    @Test
    void getAllGeneratedSeats() {
        List<Seat> seats = seatRepository.findAll();
        assertThat(seats).hasSize(12000);
    }

    @Test
    void getFirstGeneratedSeat() {
        Seat seat = seatRepository.findSeatById(1L);
        assertThat(seat.getColumnNumber()).isEqualTo(1);
        assertThat(seat.getRowNumber()).isEqualTo(1);
        assertThat(seat.getSector().getId()).isEqualTo(1L);
        assertThat(seat.getType()).isEqualTo(SeatType.STANDING);
        assertThat(seat.getStage().getId()).isEqualTo(1L);
    }

    @Test
    void getFiftyFirstGeneratedSeat() {
        Seat seat = seatRepository.findSeatById(51L);
        assertThat(seat.getColumnNumber()).isEqualTo(1);
        assertThat(seat.getRowNumber()).isEqualTo(6);
        assertThat(seat.getSector().getId()).isEqualTo(3L);
        assertThat(seat.getType()).isEqualTo(SeatType.SEATING);
        assertThat(seat.getStage().getId()).isEqualTo(1L);
    }

    @Test
    void getHundredFirstGeneratedSeat() {
        Seat seat = seatRepository.findSeatById(101L);
        assertThat(seat.getColumnNumber()).isEqualTo(1);
        assertThat(seat.getRowNumber()).isEqualTo(1);
        assertThat(seat.getSector().getId()).isEqualTo(1L);
        assertThat(seat.getType()).isEqualTo(SeatType.STANDING);
        assertThat(seat.getStage().getId()).isEqualTo(2L);
    }
}


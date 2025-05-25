package at.ac.tuwien.sepr.groupphase.backend.customvalidatorstest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithIdDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import jakarta.validation.Validator;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class SeatValidatorsTest {
    @Autowired
    Validator validator;
    @Autowired
    SeatRepository seatRepository;

    @Test
    void duplicatedSeatHasViolations() {
        Seat seat = seatRepository.findSeatById(1L);
        SeatMinimalDto seatDto = new SeatMinimalDto();
        seatDto.setStageId(seat.getStage().getId());
        seatDto.setColumnNumber(seat.getColumnNumber());
        seatDto.setRowNumber(seat.getRowNumber());
        Set<ConstraintViolation<SeatMinimalDto>> violations = validator.validate(seatDto);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Combination of seat row and column must be unique for each stage");
    }

    @Test
    void duplicatedSeatWithTheSameIdHasNoViolations() {
        Seat seat = seatRepository.findSeatById(1L);

        SeatWithIdDto seatDto = new SeatWithIdDto();
        seatDto.setId(seat.getId());
        seatDto.setStageId(seat.getStage().getId());
        seatDto.setColumnNumber(seat.getColumnNumber());
        seatDto.setRowNumber(seat.getRowNumber());

        Set<ConstraintViolation<SeatMinimalDto>> violations = validator.validate(seatDto);
        assertThat(violations).isEmpty();
    }

    @Test
    void duplicatedSeatWithTheDifferentIdHasViolations() {
        Seat seat = seatRepository.findSeatById(1L);

        SeatWithIdDto seatDto = new SeatWithIdDto();
        seatDto.setId(0L);
        seatDto.setStageId(seat.getStage().getId());
        seatDto.setColumnNumber(seat.getColumnNumber());
        seatDto.setRowNumber(seat.getRowNumber());

        Set<ConstraintViolation<SeatMinimalDto>> violations = validator.validate(seatDto);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Combination of seat row and column must be unique for each stage");
    }

}

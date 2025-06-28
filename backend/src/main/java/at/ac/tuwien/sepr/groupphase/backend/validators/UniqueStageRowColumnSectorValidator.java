package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatDto;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumnSector;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validator for checking if given Seat has unique Stage, Row, Column, Sector
 * combination when it's a SEATING type.
 */
@Component
public class UniqueStageRowColumnSectorValidator
        implements ConstraintValidator<UniqueStageRowColumnSector, List<SeatDto>> {

    @Autowired
    public UniqueStageRowColumnSectorValidator(SeatRepository seatRepository) {
    }

    @Override
    public boolean isValid(List<SeatDto> seats, ConstraintValidatorContext context) {
        if (seats == null || seats.isEmpty() || seats.size() == 1) {
            return true;
        }

        List<SeatDto> checkedSeats = new ArrayList<SeatDto>();

        for (SeatDto seatDto : seats) {
            if (seatDto == null || seatDto.getType() != SeatType.SEATING) {
                continue;
            }

            // check if checkedSeats contains a seat with the same row, column, and sector
            if (checkedSeats.stream().anyMatch(
                    s -> s.getRowNumber().equals(seatDto.getRowNumber()) 
                    && s.getColumnNumber().equals(seatDto.getColumnNumber()) 
                    && s.getSectorId().equals(seatDto.getSectorId()))) {
                return false;
            }

            checkedSeats.add(seatDto);

        }
        return true;
    }
}
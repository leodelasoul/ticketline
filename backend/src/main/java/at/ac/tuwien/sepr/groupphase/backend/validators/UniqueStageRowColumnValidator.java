package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumn;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validator for checking if given Seat has unique Stage, Row, Column combination.
 */
@Component
public class UniqueStageRowColumnValidator implements ConstraintValidator<UniqueStageRowColumn, Object> {

    //TODO: Use it for seat creation or remove it

    @Autowired
    private SeatRepository seatRepository;

    @Override
    public boolean isValid(Object seat, ConstraintValidatorContext context) {
        if (seat == null || seatRepository == null) {
            return true;
        }
        /*
        Seat existingSeat = seatRepository.findSeatByStageIdAndRowNumberAndColumnNumber(seat.getStageId(), seat.getRowNumber(), seat.getColumnNumber());
        if (existingSeat == null) {
            return true;
        }
        return seat.getId() == existingSeat.getId();
         */
        return true;
    }
}

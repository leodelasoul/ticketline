package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithIdDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueOrder;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumn;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueStageRowColumnValidator implements ConstraintValidator<UniqueStageRowColumn, SeatMinimalDto> {

    @Autowired
    private SeatRepository seatRepository;

    @Override
    public boolean isValid(SeatMinimalDto seat, ConstraintValidatorContext context) {
        if (seat == null || seatRepository == null) {
            return true;
        }
        Seat existingSeat = seatRepository.findSeatByStageIdAndRowNumberAndColumnNumber(seat.getStageId(), seat.getRowNumber(), seat.getColumnNumber());
        if (existingSeat == null) {
            return true;
        }
        return seat.getId() == existingSeat.getId();

    }
}

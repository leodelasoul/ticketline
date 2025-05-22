package at.ac.tuwien.sepr.groupphase.backend.validators;


import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSeatId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given SectorId exists in Sector Table in Database.
 */
public class ExistSeatIdValidator implements ConstraintValidator<ExistSeatId, Long> {

    @Autowired
    private SeatRepository seatRepository;

    @Override
    public boolean isValid(Long seatId, ConstraintValidatorContext constraintValidatorContext) {
        if (seatId == null || seatRepository == null) {
            return true;
        }
        return seatRepository.existsById(seatId);
    }
}


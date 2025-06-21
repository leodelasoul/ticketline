package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidReservationStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ReservationStatusValidator implements ConstraintValidator<ValidReservationStatus, ReservationStatus> {
    @Override
    public boolean isValid(ReservationStatus value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return value == ReservationStatus.PICKUP || value == ReservationStatus.BOUGHT;
    }
}
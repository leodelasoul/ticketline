package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistReservationId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class ExistReservationIdValidator implements ConstraintValidator<ExistReservationId, Long> {
    @Autowired
    private ReservationRepository reservationRepository;

    @Override
    public boolean isValid(Long reservationId, ConstraintValidatorContext constraintValidatorContext) {
        if (reservationId == null || reservationRepository == null) {
            return true;
        }
        return reservationRepository.existsById(reservationId);
    }
}

package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistReservationNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class ExistReservationNumberValidator implements ConstraintValidator<ExistReservationNumber, Long> {
    @Autowired
    private ReservationRepository reservationRepository;

    @Override
    public boolean isValid(Long reservationNumber, ConstraintValidatorContext constraintValidatorContext) {
        if (reservationNumber == null || reservationRepository == null) {
            return true;
        }
        return reservationRepository.existsByNumber(reservationNumber);
    }
}

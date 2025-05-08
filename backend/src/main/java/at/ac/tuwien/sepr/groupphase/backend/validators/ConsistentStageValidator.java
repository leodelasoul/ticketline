package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentStage;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.LazyInitializationException;
import org.springframework.stereotype.Component;


@Component
public class ConsistentStageValidator implements ConstraintValidator<ConsistentStage, Reservation> {

    @Override
    public boolean isValid(Reservation reservation, ConstraintValidatorContext constraintValidatorContext) {
        if (reservation == null) {
            return true;
        }
        try {
            Stage seatStage = reservation.getSeat().getStage();
            Stage performanceStage = reservation.getPerformance().getStage();
            return seatStage.equals(performanceStage);
        } catch (LazyInitializationException e) {
            return true;
        }
    }
}

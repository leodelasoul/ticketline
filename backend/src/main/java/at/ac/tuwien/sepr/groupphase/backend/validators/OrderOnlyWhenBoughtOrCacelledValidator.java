package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.OrderOnlyWhenBoughtOrCacelled;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;


@Component
public class OrderOnlyWhenBoughtOrCacelledValidator implements ConstraintValidator<OrderOnlyWhenBoughtOrCacelled, Reservation> {

    @Override
    public boolean isValid(Reservation reservation, ConstraintValidatorContext context) {
        if (reservation == null) {
            return true;
        }
        if (reservation.getOrder() == null && (reservation.getStatus() == ReservationStatus.PICKUP || reservation.getStatus() == ReservationStatus.CANCELLED)) {
            return true;
        }
        return reservation.getOrder() != null && (reservation.getStatus() == ReservationStatus.CANCELLED || reservation.getStatus() == ReservationStatus.BOUGHT);
    }
}


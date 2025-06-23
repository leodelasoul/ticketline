package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationWithOrderAndIdDto;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.OrderOnlyWhenBoughtOrCacelled;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

/**
 * Validator for checking if given Reservation has order only when status is not pick up.
 */
@Component
public class OrderOnlyWhenBoughtOrCacelledValidator implements ConstraintValidator<OrderOnlyWhenBoughtOrCacelled, ReservationWithOrderAndIdDto> {

    @Override
    public boolean isValid(ReservationWithOrderAndIdDto reservation, ConstraintValidatorContext context) {
        if (reservation == null) {
            return true;
        }
        return switch (reservation.getStatus()) {
            case BOUGHT -> reservation.getOrderId() != 0;
            case PICKUP, PENDING -> reservation.getOrderId() == 0;
            case CANCELLED -> true;
        };
    }
}


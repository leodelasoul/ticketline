package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistOrderId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given OrderId exists in Order Table in Database.
 */
public class ExistOrderIdValidator implements ConstraintValidator<ExistOrderId, Long> {

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public boolean isValid(Long orderId, ConstraintValidatorContext constraintValidatorContext) {
        if (orderId == null || orderRepository == null) {
            return true;
        }
        return orderRepository.existsById(orderId);
    }
}

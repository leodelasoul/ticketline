package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueOrder;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;



@Component
public class UniqueOrderValidator implements ConstraintValidator<UniqueOrder, Order> {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Override
    public boolean isValid(Order order, ConstraintValidatorContext context) {
        if (order == null) {
            return true;
        }
        if (invoiceRepository == null) {
            return true;
        }
        return !invoiceRepository.existsByOrder(order);
    }
}

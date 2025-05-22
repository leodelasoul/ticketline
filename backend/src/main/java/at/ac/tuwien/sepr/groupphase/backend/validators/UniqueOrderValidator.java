package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueOrder;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validator for checking if given Invoice has unique Order.
 */
@Component
public class UniqueOrderValidator implements ConstraintValidator<UniqueOrder, InvoiceMinimalDto> {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Override
    public boolean isValid(InvoiceMinimalDto invoice, ConstraintValidatorContext context) {
        if (invoice == null) {
            return true;
        }
        if (invoiceRepository == null) {
            return true;
        }
        Invoice existingInvoice = invoiceRepository.findInvoiceByOrderId(invoice.getOrderId());
        if (existingInvoice == null) {
            return true;
        }
        return existingInvoice.getId() == invoice.getInvoiceId();
    }
}

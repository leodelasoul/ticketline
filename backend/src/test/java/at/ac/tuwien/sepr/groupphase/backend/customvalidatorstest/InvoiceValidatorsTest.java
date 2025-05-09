package at.ac.tuwien.sepr.groupphase.backend.customvalidatorstest;


import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class InvoiceValidatorsTest {
    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private Validator validator;

    @Test
    void invoiceWithDuplicatedOrderHasViolations() {
        Invoice invoice = invoiceRepository.findInvoiceById(1L);
        Invoice duplicatedInvoice = Invoice.InvoiceBuilder.anInvoice()
            .withId(-1L)
            .withOrder(invoice.getOrder())
            .withCreationDate(invoice.getCreationDate())
            .build();

        Set<ConstraintViolation<Invoice>> violations = validator.validate(duplicatedInvoice);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Order needs to be unique for each invoice");
    }

    @Test
    void invoiceWithDuplicatedOrderButTheSameIdHasNoViolations() {
        Set<ConstraintViolation<Invoice>> violations = validator.validate(invoiceRepository.findInvoiceById(1L));
        assertThat(violations).isEmpty();
    }
}

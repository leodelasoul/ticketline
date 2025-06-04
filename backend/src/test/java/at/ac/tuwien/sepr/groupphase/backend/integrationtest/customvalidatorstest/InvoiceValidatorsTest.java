package at.ac.tuwien.sepr.groupphase.backend.integrationtest.customvalidatorstest;


import at.ac.tuwien.sepr.groupphase.backend.datagenerator.DataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Order(1)
public class InvoiceValidatorsTest extends BaseIntegrationTest {

    @Autowired
    private DataGenerator dataGenerator;
    @Autowired
    private InvoiceRepository invoiceRepository;
    @Autowired
    private Validator validator;

    @BeforeAll
    void initTestData() {
        dataGenerator.generateData();
    }

    @Test
    void invoiceWithDuplicatedOrderHasViolations() {
        Invoice invoice = invoiceRepository.findInvoiceById(1L);
        InvoiceMinimalDto duplicatedInvoice = new InvoiceMinimalDto();
        duplicatedInvoice.setOrderId(invoice.getOrder().getId());

        Set<ConstraintViolation<InvoiceMinimalDto>> violations = validator.validate(duplicatedInvoice);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Order needs to be unique for each invoice");
    }

    @Test
    void invoiceWithDuplicatedOrderButTheSameIdHasNoViolations() {
        Invoice invoice = invoiceRepository.findInvoiceById(1L);
        InvoiceDto duplicatedInvoice = new InvoiceDto();
        duplicatedInvoice.setOrderId(invoice.getOrder().getId());
        duplicatedInvoice.setInvoiceId(invoice.getId());
        duplicatedInvoice.setCreationDate(invoice.getCreationDate());
        Set<ConstraintViolation<InvoiceDto>> violations = validator.validate(duplicatedInvoice);
        assertThat(violations).isEmpty();
    }
}

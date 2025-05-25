package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;


import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class InvoiceGenerationTest {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Test
    void getAllGeneratedInvoices() {
        List<Invoice> invoices = invoiceRepository.findAll();
        assertThat(invoices).hasSize(400);
    }

    @Test
    void getFirstGeneratedInvoice() {
        Invoice invoice = invoiceRepository.findInvoiceById(1L);
        assertThat(invoice.getOrder().getId()).isEqualTo(1);
        assertThat(invoice.getCreationDate().toLocalDate()).isEqualTo(LocalDateTime.now().toLocalDate());
    }

    @Test
    void getTenthGeneratedInvoice() {
        Invoice invoice = invoiceRepository.findInvoiceById(10L);
        assertThat(invoice.getOrder().getId()).isEqualTo(10);
        assertThat(invoice.getCreationDate().toLocalDate()).isEqualTo(LocalDateTime.now().plusDays(1).plusHours(3).toLocalDate());
    }
}
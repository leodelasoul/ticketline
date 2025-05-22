package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for data generation for Invoice.
 */
@Component
public class InvoiceDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;

    private static final LocalDateTime TEST_INVOICE_DATE = LocalDateTime.now();


    @Autowired
    public InvoiceDataGenerator(InvoiceRepository invoiceRepository, OrderRepository orderRepository) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (invoiceRepository.count() > 0) {
            LOGGER.info("Invoices already generated");
        } else {
            List<Invoice> invoices = generateInvoices();
            LOGGER.info("Successfully generated {} invoices", invoices.size());
        }
    }

    private List<Invoice> generateInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        try {
            LOGGER.info("generating {} invoices entries", orderRepository.count());
            for (int i = 1; i <= orderRepository.count(); i++) {
                Invoice invoice = Invoice.InvoiceBuilder.anInvoice()
                    .withCreationDate(TEST_INVOICE_DATE.plusDays(i / 10).plusHours(i / 3))
                    .withOrder(orderRepository.getReferenceById((long) i))
                    .build();
                LOGGER.debug("saving invoice {}", invoice);
                invoiceRepository.save(invoice);
                invoices.add(invoice);
            }
        } catch (Exception e) {
            LOGGER.error("error generating invoices", e);
        }
        return invoices;
    }
}


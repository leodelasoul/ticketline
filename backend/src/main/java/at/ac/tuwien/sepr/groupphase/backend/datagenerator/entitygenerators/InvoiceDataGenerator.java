package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.InvoiceService;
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
    private static final LocalDateTime TEST_INVOICE_DATE = LocalDateTime.now();
    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final IInvoiceService invoiceService;


    @Autowired
    public InvoiceDataGenerator(InvoiceRepository invoiceRepository, OrderRepository orderRepository, ReservationRepository reservationRepository, IInvoiceService invoiceService) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
        this.reservationRepository = reservationRepository;
        this.invoiceService = invoiceService;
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
                Invoice invoice = Invoice.builder()
                    .invoiceNumber(i + 10000000L)
                    .creationDate(TEST_INVOICE_DATE.plusDays(i / 10).plusHours(i / 3))
                    .order(orderRepository.getReferenceById((long) i))
                    .build();
                LOGGER.debug("saving invoice {}", invoice);
                invoiceRepository.save(invoice);
                invoices.add(invoice);
            }
            for (Reservation reservation : reservationRepository.findAll()) {
                if (reservation.getOrder() != null
                    && invoiceRepository.findInvoicesByOrderId(reservation.getOrder().getId()).size() < 2
                    && reservation.getStatus() == ReservationStatus.CANCELLED) {
                    invoiceService.createInvoice(reservation.getOrder().getId());
                }
            }


        } catch (Exception e) {
            LOGGER.error("error generating invoices", e);
        }
        return invoices;
    }
}


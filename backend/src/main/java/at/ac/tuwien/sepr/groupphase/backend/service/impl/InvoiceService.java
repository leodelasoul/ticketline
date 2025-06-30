package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceReservationDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.PriceId;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.InvoiceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class InvoiceService implements IInvoiceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    //Constant Strings for Invoice generation
    private static final String COMPANY_LOGO = "TicketLine";
    private static final String COMPANY_NAME = "TicketLine GmbH";
    private static final String COMPANY_STREET = "Musterstrasse 1/3";
    private static final String COMPANY_CITY = "1010 Wien";
    private static final String COMPANY_TELEFON = "+43 123 4567890";
    private static final String COMPANY_MAIL = "ticketline425@gmail.com";
    private static final String COMPANY_UID = "ATU12345678";
    private static final int UST = 13;
    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final ReservationRepository reservationRepository;
    private final PriceRepository priceRepository;
    private final InvoiceMapper invoiceMapper;

    @Autowired
    public InvoiceService(InvoiceRepository invoiceRepository, OrderRepository orderRepository, ReservationRepository reservationRepository, PriceRepository priceRepository, InvoiceMapper invoiceMapper) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
        this.reservationRepository = reservationRepository;
        this.priceRepository = priceRepository;
        this.invoiceMapper = invoiceMapper;
    }

    @Override
    public ImageDto getInvoice(Long orderId) {
        LOGGER.debug("Getting invoice for order id: {}", orderId);
        return generateInvoice(orderId, false);
    }

    @Override
    public ImageDto getCancellationInvoice(Long orderId) {
        LOGGER.debug("Getting cancellation invoice for order id: {}", orderId);
        return generateInvoice(orderId, true);
    }

    @Transactional
    @Override
    public InvoiceDetailDto createInvoice(Long orderId) {
        LOGGER.debug("Creating invoice for order id: {}", orderId);
        Invoice invoice = Invoice.builder()
            .order(orderRepository.findOrderById(orderId))
            .creationDate(LocalDateTime.now())
            .invoiceNumber(getInvoiceNumber())
            .build();
        invoice = invoiceRepository.save(invoice);

        return InvoiceDetailDto.builder()
            .invoiceNumber(invoice.getInvoiceNumber())
            .creationDate(invoice.getCreationDate())
            .id(invoice.getId())
            .orderId(invoice.getOrder().getId())
            .build();
    }

    private Long getInvoiceNumber() {
        LOGGER.trace("Getting invoice number");
        if (invoiceRepository.count() == 0) {
            return 10000000L;
        } else {
            return invoiceRepository.findMaxInvoiceNumber() + 1;
        }
    }

    @Override
    public InvoiceDetailDto getProperInvoice(Long orderId, boolean cancellation) {
        LOGGER.debug("Getting proper invoice for order id: {} with cancellation = {}", orderId, cancellation);
        List<Invoice> invoices = invoiceRepository.findInvoicesByOrderId(orderId);
        if (invoices.size() == 1 && ! cancellation) {
            return invoiceMapper.toInvoiceDetailDto(invoices.getFirst());
        }
        if (invoices.size() == 2) {
            Invoice invoice1 = invoices.get(0);
            Invoice invoice2 = invoices.get(1);
            if (cancellation) {
                if (invoice1.getCreationDate().isBefore(invoice2.getCreationDate())) {
                    return invoiceMapper.toInvoiceDetailDto(invoice2);
                } else {
                    return invoiceMapper.toInvoiceDetailDto(invoice1);
                }
            } else {
                if (invoice2.getCreationDate().isBefore(invoice1.getCreationDate())) {
                    return invoiceMapper.toInvoiceDetailDto(invoice2);
                } else {
                    return invoiceMapper.toInvoiceDetailDto(invoice1);
                }
            }
        }
        if (cancellation) {
            throw new NotFoundException("There is no cancellation invoice for this order");
        }
        throw new NotFoundException("There is no invoice for this order");


    }

    private ImageDto generateInvoice(Long orderId, boolean cancellation) {
        LOGGER.trace("Generating invoice for order id: {}", orderId);
        String description = "Rechnung / Invoice";
        if (cancellation) {
            description = "Storno-Rechnung / Cancellation Invoice";
        }
        Order order = orderRepository.findOrderById(orderId);
        if (order == null) {
            throw new NotFoundException("Given order does not exist");
        }
        List<Reservation> reservations = reservationRepository.findReservationsByOrder(order);
        InvoiceDetailDto invoice = getProperInvoice(orderId, cancellation);
        if (invoice == null) {
            throw new NotFoundException("Could not find invoice for this order");
        }
        if (reservations.isEmpty()) {
            throw new NotFoundException("Could not find any reservations for this order");
        }

        //PDF CREATION
        PDDocument document = new PDDocument();
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        try {
            float margin = 50;
            float y = 780;
            PDPageContentStream cs = new PDPageContentStream(document, page);
            // COMPANY NAME TOP LEFT
            cs.setNonStrokingColor(Color.BLUE);
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 20);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText(COMPANY_LOGO);
            cs.endText();

            // RESET TO BLACK
            cs.setNonStrokingColor(Color.BLACK);
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.beginText();
            cs.newLineAtOffset(margin, y - 25);
            cs.showText(COMPANY_LOGO + " · " + COMPANY_STREET + " · " + COMPANY_CITY);
            cs.endText();

            // CUSTOMER ADDRESS (LEFT MIDDLE)
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
            cs.newLineAtOffset(margin, y - 80);
            cs.showText("An");
            cs.newLineAtOffset(0, - 15);
            cs.showText(order.getFirstName() + " " + order.getLastName());
            cs.newLineAtOffset(0, - 15);
            cs.showText(order.getStreet());
            cs.newLineAtOffset(0, - 15);
            cs.showText(order.getCity());
            cs.newLineAtOffset(0, - 15);
            cs.showText(order.getCountry());
            cs.endText();

            // RIGHT COLUMN (SELLER INFO)
            float rightX = page.getMediaBox().getWidth() - margin - 200;

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(rightX, y);
            cs.showText(COMPANY_NAME);
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(rightX, y - 15);
            cs.showText(COMPANY_STREET);
            cs.newLineAtOffset(0, - 12);
            cs.showText(COMPANY_CITY);
            cs.newLineAtOffset(0, - 20);
            cs.showText("Telefon: " + COMPANY_TELEFON);
            cs.newLineAtOffset(0, - 12);
            cs.showText("E-Mail: " + COMPANY_MAIL);
            cs.endText();

            // UID and reference Rechnung number
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(rightX, y - 90);
            cs.showText("UID: " + COMPANY_UID);
            cs.newLineAtOffset(0, - 12);
            if (cancellation) {
                cs.showText("Original RechnungNr.: " + getProperInvoice(orderId, false).getInvoiceNumber());
            }
            cs.endText();


            // INVOICE INFO (BOTTOM RIGHT)
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(rightX, y - 130);
            cs.showText("RechnungNr.: " + invoice.getInvoiceNumber());
            cs.newLineAtOffset(0, - 12);
            cs.showText("Rechnungsdatum: " + invoice.getCreationDate().format(DateTimeFormatter.ISO_DATE));
            cs.endText();

            // RECHNUNG TITLE
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
            cs.newLineAtOffset(margin, y - 200);
            cs.showText(description);
            cs.endText();


            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);

            float total = 0;
            // Line 1: Description + Amount
            float tableStartY = y - 220;
            rightX = page.getMediaBox().getWidth() - margin - 100;
            for (Reservation reservation : reservations) {
                InvoiceReservationDetailDto dto = reservationRepository.findReservationDetail(reservation.getId());
                if (dto == null) {
                    throw new NotFoundException("Could not find reservation from this order");
                }
                cs.beginText();
                cs.newLineAtOffset(margin, tableStartY);
                String event = dto.getEventName() + " | " + dto.getArtist() + " on " + dto.getPerformanceStart().format(DateTimeFormatter.ISO_LOCAL_DATE);
                if (event.lines().anyMatch(line -> line.length() > 60)) {
                    event = event.substring(0, 57);
                    event += "...";
                }
                cs.showText(event);
                cs.endText();
                cs.beginText();
                cs.newLineAtOffset(rightX, tableStartY);
                float price = priceRepository.findPriceById(PriceId.builder()
                    .performanceId(dto.getPerformanceId())
                    .sectorId(dto.getSectorId())
                    .build()).getPrice();
                if (price == 0) {
                    throw new NotFoundException("Could not find price for ticket from this order");
                }
                cs.showText("EUR " + price);
                cs.endText();
                tableStartY -= 15;
                total += price;
            }
            // Line 4: Subtotal
            cs.beginText();
            cs.newLineAtOffset(rightX, tableStartY - 75);
            cs.showText("EUR " + (total - total * UST / 100));
            cs.endText();

            // Line 5: VAT
            cs.beginText();
            cs.newLineAtOffset(rightX - 80, tableStartY - 90);
            cs.showText("+ " + UST + "% USt");
            cs.endText();

            cs.beginText();
            cs.newLineAtOffset(rightX, tableStartY - 90);
            cs.showText("EUR " + total * UST / 100);
            cs.endText();

            // Line 6: Separator (simulate with underscores)
            cs.beginText();
            cs.newLineAtOffset(rightX - 80, tableStartY - 100);
            cs.showText("----------------------------------------------");
            cs.endText();

            // Line 7: Total
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.beginText();
            cs.newLineAtOffset(rightX - 80, tableStartY - 115);
            cs.showText("Summe");
            cs.endText();

            cs.beginText();
            cs.newLineAtOffset(rightX, tableStartY - 115);
            cs.showText("EUR " + total);
            cs.endText();

            cs.close();
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            document.save(stream);
            document.close();

            return ImageDto.builder()
                .image(stream.toByteArray())
                .mimeType("application/pdf")
                .build();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

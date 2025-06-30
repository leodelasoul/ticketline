package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.PriceId;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import at.ac.tuwien.sepr.groupphase.backend.service.ITicketService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TicketService implements ITicketService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final ReservationRepository reservationRepository;
    private final PriceRepository priceRepository;
    private final IInvoiceService invoiceService;

    @Autowired
    public TicketService(ReservationRepository reservationRepository, PriceRepository priceRepository, IInvoiceService invoiceService) {
        this.reservationRepository = reservationRepository;
        this.priceRepository = priceRepository;
        this.invoiceService = invoiceService;
    }

    @Override
    public ImageDto generateSingleTicket(Long reservationId) {
        LOGGER.debug("Generating single ticket for reservation {}", reservationId);
        if (! reservationRepository.existTicketBought(reservationId)) {
            throw new NotFoundException("There are no active tickets with given parameters");
        }
        List<Reservation> reservations = new ArrayList<>();
        reservations.add(reservationRepository.findReservationById(reservationId));
        return generateTickets(reservations);
    }

    @Override
    public ImageDto generateTicketsFromEntireOrder(Long orderId) {
        LOGGER.debug("Generating tickets from order {}", orderId);
        if (! reservationRepository.existTicketBoughtByOrderId(orderId)) {
            throw new NotFoundException("Thera are no active tickets for this order");
        }
        List<Reservation> reservations = reservationRepository.findReservationsByOrderId(orderId);
        return generateTickets(reservations);
    }

    private ImageDto generateTickets(List<Reservation> reservations) {
        LOGGER.trace("Generating tickets");
        PDDocument document = new PDDocument();
        reservations = reservations.stream().sorted(Comparator.comparingInt((Reservation r) -> r.getSeat().getRowNumber())
            .thenComparingInt((Reservation r) -> r.getSeat().getColumnNumber())).toList();
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.BOUGHT) {
                generatePDFSingleTicket(reservation, document);
            }
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            document.save(output);
            document.close();
            return ImageDto.builder()
                .image(output.toByteArray())
                .mimeType("application/pdf")
                .build();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void generatePDFSingleTicket(Reservation reservation, PDDocument document) {
        LOGGER.trace("Generating single ticket for reservation {}", reservation.getId());
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        try {
            PDPageContentStream cs = new PDPageContentStream(document, page);
            float margin = 30;
            float y = 780;

            //Header
            cs.setNonStrokingColor(Color.BLUE);
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 48);
            cs.beginText();
            cs.newLineAtOffset(margin, y);
            cs.showText("Ticket System");
            cs.endText();

            //Ticket Info
            cs.setNonStrokingColor(Color.BLACK);
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.beginText();
            cs.newLineAtOffset(margin, y - 30);
            cs.showText("ORDER INFORMATION");
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
            cs.newLineAtOffset(margin, y - 45);
            cs.showText(reservation.getOrder().getFirstName() + " " + reservation.getOrder().getLastName());
            cs.endText();

            InvoiceDetailDto invoice = invoiceService.getProperInvoice(reservation.getOrder().getId(), false);

            // Ticket details
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
            cs.newLineAtOffset(margin + 200, y - 30);
            cs.showText("TicketNr.: " + invoice.getInvoiceNumber() + "-" + (reservation.getId() + 8919));
            cs.newLineAtOffset(0, - 15);
            cs.showText("OrderNr.: " + invoice.getInvoiceNumber());
            cs.newLineAtOffset(0, - 15);
            cs.showText("Order Date: " + invoice.getCreationDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            cs.newLineAtOffset(0, - 15);
            cs.showText("Payment: Karte");
            cs.newLineAtOffset(0, - 15);
            cs.showText("Email: " + reservation.getOrder().getEmail());
            cs.endText();

            //QR Codes and BarCodes
            PDImageXObject qrCode = PDImageXObject.createFromByteArray(document, generateQRCode(reservation), "QR Code");
            cs.drawImage(qrCode, 410, y - 110, 180, 180);

            //Division
            cs.setStrokingColor(0, 0, 0); // Black color
            cs.setLineWidth(1f);
            cs.moveTo(0, y - 120);
            cs.lineTo(1000, y - 120);
            cs.stroke();

            y -= 120;

            // --- Main Text Fields ---
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(250, y - 50);
            cs.showText(reservation.getPerformance().getEvent().getVenue().getName());
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(250, y - 70);
            cs.showText(reservation.getPerformance().getEvent().getVenue().getStreet() + ", "
                + reservation.getPerformance().getEvent().getVenue().getZipCode() + " "
                + reservation.getPerformance().getEvent().getVenue().getCity() + ", ");
            cs.endText();
            // --- Ticket Info ---
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(250, y - 90);
            cs.showText("Stage: " + reservation.getSeat().getStage().getName());
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
            cs.newLineAtOffset(250, y - 110);
            cs.showText("Sector: " + reservation.getSeat().getSector().getName());
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(250, y - 130);
            if (reservation.getSeat().getType() == SeatType.STANDING) {
                cs.showText("Standing Area");
            } else {
                cs.showText("Row: " + reservation.getSeat().getRowNumber() + " Seat: " + reservation.getSeat().getColumnNumber());
            }
            cs.endText();


            // --- Main Artist ---
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
            cs.newLineAtOffset(margin, y - 50);
            cs.showText(reservation.getPerformance().getArtist().getName());
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
            cs.newLineAtOffset(margin, y - 70);
            cs.showText(reservation.getPerformance().getEvent().getName());
            cs.endText();


            // --- Price and Time ---
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(margin, y - 90);
            cs.showText(reservation.getPerformance().getStartTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(margin, y - 110);
            cs.showText("€ " + priceRepository.findPriceById(PriceId.builder()
                .sectorId(reservation.getSeat().getSector().getId())
                .performanceId(reservation.getPerformance().getId())
                .build()).getPrice());
            cs.endText();


            // --- Footer Right Text (simplified) ---
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 7);
            cs.newLineAtOffset(450, y - 50);
            cs.showText("TicketSystem GmbH");
            cs.newLineAtOffset(0, - 10);
            cs.showText("Musterstrasse 1/3");
            cs.newLineAtOffset(0, - 10);
            cs.showText("1010 Wien");
            cs.endText();

            cs.drawImage(qrCode, 440, y - 150, 75, 75);

            //Division
            cs.setStrokingColor(0, 0, 0); // Black color
            cs.setLineWidth(1f);
            cs.moveTo(0, y - 180);
            cs.lineTo(1000, y - 180);
            cs.stroke();

            y -= 230;

            //Instructions
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(margin, y - 30);
            cs.showText("USAGE AND APPLICATION INSTRUCTIONS");
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(margin, y - 50);
            cs.setLeading(13f); // line spacing
            cs.showText("• Print the ticket");
            cs.newLine();
            cs.showText("• Ticket is only valid for single entry and will be invalidated at first check");
            cs.newLine();
            cs.showText("  (unless otherwise specified)");
            cs.newLine();
            cs.showText("• Only tickets with good print quality can be read by the scanner at the entrance");
            cs.newLine();
            cs.showText("• Please protect the ticket from moisture and dirt");
            cs.newLine();
            cs.showText("• Please fold the ticket according to the instructions below");
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 10);
            cs.newLineAtOffset(margin, y - 150);
            cs.showText("We wish you a great time at your event!");
            cs.endText();

            y -= 180;
            // Folding instructions
            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
            cs.newLineAtOffset(margin, y - 30);
            cs.showText("FOLDING INSTRUCTIONS");
            cs.endText();

            cs.beginText();
            cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
            cs.newLineAtOffset(margin, y - 50);
            cs.setLeading(13f);
            cs.showText("1. FOLD THE TICKET IN THE MIDDLE");
            cs.newLine();
            cs.showText("   along the dashed line (Fold Mark 1) so that the printed side is on the outside.");
            cs.newLine();
            cs.showText("2. FOLD THE TICKET AGAIN");
            cs.newLine();
            cs.showText("   along the second dashed line (Fold Mark 2) so that the folding instructions disappear.");
            cs.newLine();
            cs.showText("3. DONE!");
            cs.newLine();
            cs.showText("   Now you have the original ticket on one side,");
            cs.newLine();
            cs.showText("   booking information and barcode on the other.");
            cs.newLine();
            cs.showText("   You are ready for check-in.");
            cs.endText();

            cs.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private byte[] generateQRCode(Reservation reservation) {
        LOGGER.trace("Generating QR code for reservation: {}", reservation);
        String qrCodeInfo = "Client: " + reservation.getOrder().getFirstName() + " " + reservation.getOrder().getLastName() + "\n"
            + "Performance: " + reservation.getPerformance().getArtist().getName() + "\n"
            + "Date: " + reservation.getPerformance().getStartTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) + "\n"
            + "Stage: " + reservation.getPerformance().getStage().getName() + "\n"
            + "Sector: " + reservation.getSeat().getSector().getName() + "\n"
            + "Row: " + reservation.getSeat().getRowNumber() + " Seat: " + reservation.getSeat().getColumnNumber();

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        try {
            BitMatrix bitMatrix = qrCodeWriter.encode(qrCodeInfo, BarcodeFormat.QR_CODE, 180, 180);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", output);
            return output.toByteArray();
        } catch (WriterException | IOException e) {
            throw new RuntimeException(e);
        }
    }

}

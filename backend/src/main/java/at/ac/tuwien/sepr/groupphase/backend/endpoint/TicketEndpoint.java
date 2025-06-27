package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ICallerVerificationService;
import at.ac.tuwien.sepr.groupphase.backend.service.ITicketService;
import java.lang.invoke.MethodHandles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ticket")
public class TicketEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ITicketService ticketService;
    private final ICallerVerificationService callerVerificationService;

    @Autowired
    public TicketEndpoint(ITicketService ticketService, ICallerVerificationService callerVerificationService) {
        this.ticketService = ticketService;
        this.callerVerificationService = callerVerificationService;
    }

    /**
     * Calls backend to generate Ticket and returns it.
     *
     * @param reservationId id of a Reservation for which ticket should be generated
     * @return Generated Ticket as PDF
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getGeneratedSingleTicket(@PathVariable("id") Long reservationId) {
        LOGGER.info("GET api/v1/ticket/{}", reservationId);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerByReservation(auth.getName(), reservationId)) {
            ImageDto imageDto = ticketService.generateSingleTicket(reservationId);
            MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());
            return ResponseEntity.ok()
                .contentType(mediaType)
                .body(imageDto.getImage());
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    /**
     * Calls backend to generate all tickets for given orders and returns them.
     *
     * @param orderId id of order for which tickets should be generated
     * @return Generated tickets as one PDF
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/order/{id}")
    public ResponseEntity<byte[]> getGeneratedTicketsWithOrder(@PathVariable("id") Long orderId) {
        LOGGER.info("GET api/v1/ticket/order/{}", orderId);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerWithOrder(auth.getName(), orderId)) {
            ImageDto imageDto = ticketService.generateTicketsFromEntireOrder(orderId);
            MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());

            return ResponseEntity.ok()
                .contentType(mediaType)
                .body(imageDto.getImage());
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }
}

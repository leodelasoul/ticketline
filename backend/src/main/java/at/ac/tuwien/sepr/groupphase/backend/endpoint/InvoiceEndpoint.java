package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ICallerVerificationService;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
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
@RequestMapping("/api/v1/invoice")
public class InvoiceEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IInvoiceService invoiceService;
    private final ICallerVerificationService callerVerificationService;

    @Autowired
    public InvoiceEndpoint(IInvoiceService invoiceService, ICallerVerificationService callerVerificationService) {
        this.invoiceService = invoiceService;
        this.callerVerificationService = callerVerificationService;
    }

    /**
     * Calls backend to generate Invoice and returns it.
     *
     * @param orderId id of order for which Invoice should be generated
     * @return generated Invoice
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getGeneratedInvoice(@PathVariable("id") Long orderId) {
        LOGGER.info("GET api/v1/invoice/{}", orderId);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerWithOrder(auth.getName(), orderId)) {
            ImageDto imageDto = invoiceService.getInvoice(orderId);
            MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());

            return ResponseEntity.ok()
                .contentType(mediaType)
                .body(imageDto.getImage());
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }

    /**
     * Calls backend to generate Cancellation Invoice and returns it.
     *
     * @param orderId id of order for which Invoice should be generated
     * @return generated Cancellation Invoice
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}/cancelled")
    public ResponseEntity<byte[]> getGeneratedCancelledInvoice(@PathVariable("id") Long orderId) {
        LOGGER.info("GET api/v1/invoice/{}/cancelled", orderId);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerWithOrder(auth.getName(), orderId)) {
            ImageDto imageDto = invoiceService.getCancellationInvoice(orderId);
            MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());

            return ResponseEntity.ok()
                .contentType(mediaType)
                .body(imageDto.getImage());
        }
        return new ResponseEntity<>(HttpStatus.FORBIDDEN);
    }
}

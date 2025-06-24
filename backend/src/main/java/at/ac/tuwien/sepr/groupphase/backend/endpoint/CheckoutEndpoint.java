package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ICheckoutService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.lang.invoke.MethodHandles;
import java.util.Map;

/**
 * This endpoint is used for the checkout and buying functionality.
 */
@RestController
@RequestMapping("/api/v1/checkout")
public class CheckoutEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ICheckoutService checkoutService;

    public CheckoutEndpoint(ICheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    /**
     * Calculates the prices for all seats in the provided reservation group for the given performance.
     *
     * @param reservationInfoDto the DTO containing reservation group and performance info
     * @return a map where each key is a seat ID and the value is its price for the selected performance
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostMapping("/getPriceForSeats")
    public Map<Long, Float> getPriceForSeats(@RequestBody ReservationInfoDto reservationInfoDto) {
        LOG.info("getPriceForSeats");
        return checkoutService.getPrice(reservationInfoDto);
    }

    /**
     * Finalizes checkout for a complete reservation group, buying all reserved tickets for the user.
     *
     * @param checkoutDto the checkout DTO containing user, address, and reservation group details
     * @return the ID of the created order
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostMapping("/createCheckout")
    public ResponseEntity<Long> createCheckoutFromReservation(@RequestBody @Valid CheckoutDto checkoutDto) {
        LOG.info("Create checkout data for email {}", checkoutDto.getEmail());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long reservationNumber = checkoutDto.getReservationInfo().getReservationNumber();
        if (checkoutService.verifyCaller(auth.getName(), reservationNumber)) {
            Long orderId = checkoutService.buyReservedTickets(checkoutDto, auth.getName());
            return ResponseEntity.ok(orderId);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation doesnt belong to user");
    }

    /**
     * Finalizes checkout for a single ticket within a reservation group.
     *
     * @param checkoutDto the checkout DTO containing user, address, reservation group, and the single seat to buy
     * @return the ID of the created order
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostMapping("/createCheckoutSingleTicket")
    public ResponseEntity<Long> createCheckoutFromSingleReservation(@RequestBody @Valid CheckoutDto checkoutDto) {
        LOG.info("Create checkout data for email {}", checkoutDto.getEmail());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long reservationNumber = checkoutDto.getReservationInfo().getReservationNumber();
        if (checkoutService.verifyCaller(auth.getName(), reservationNumber)) {
            Long orderId = checkoutService.buySingleTicket(checkoutDto, auth.getName());
            return ResponseEntity.ok(orderId);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation doesnt belong to user");
    }
}

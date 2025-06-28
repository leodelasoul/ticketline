package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ICallerVerificationService;
import at.ac.tuwien.sepr.groupphase.backend.service.IOrderService;
import jakarta.validation.Valid;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * This endpoint is used for the checkout and buying functionality.
 */
@RestController
@RequestMapping("/api/v1/order")
public class OrderEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IOrderService orderService;
    private final ICallerVerificationService callerVerificationService;

    @Autowired
    public OrderEndpoint(IOrderService orderService, ICallerVerificationService callerVerificationService) {
        this.orderService = orderService;
        this.callerVerificationService = callerVerificationService;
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
        LOGGER.info("POST /api/v1/order/getPriceForSeats");
        LOGGER.debug("Request Body: {}", reservationInfoDto);
        return orderService.getPrice(reservationInfoDto);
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
        LOGGER.info("POST /api/v1/order/createCheckout");
        LOGGER.debug("Request Body: {}", checkoutDto);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerWithReservationNumber(auth.getName(), checkoutDto.getReservationInfo().getReservationNumber())) {
            Long orderId = orderService.buyReservedTickets(checkoutDto, auth.getName());
            return ResponseEntity.ok(orderId);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation does not belong to user");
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
        LOGGER.info("POST /api/v1/order/createCheckoutSingleTicket");
        LOGGER.debug("Request Body: {}", checkoutDto);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerWithReservationNumber(auth.getName(), checkoutDto.getReservationInfo().getReservationNumber())) {
            Long orderId = orderService.buySingleTicket(checkoutDto, auth.getName());
            return ResponseEntity.ok(orderId);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation does not belong to user");
    }

    /**
     * Cancels given order.
     *
     * @param id of an order to cancel
     * @return No content response if succeeded
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @DeleteMapping("{id}")
    public ResponseEntity<Void> cancelOrder(@PathVariable("id") long id) {
        LOGGER.info("DELETE /api/v1/order/{}/cancel", id);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (callerVerificationService.verifyCallerWithOrder(auth.getName(), id)) {
            orderService.cancelOrder(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation doesnt belong to user");
        }
    }
}

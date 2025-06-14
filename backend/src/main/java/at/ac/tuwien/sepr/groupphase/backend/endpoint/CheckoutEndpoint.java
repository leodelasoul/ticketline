package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ICheckoutService;
import at.ac.tuwien.sepr.groupphase.backend.service.IOrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/checkout")
public class CheckoutEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ICheckoutService checkoutService;
    private final IUserService userService;
    private final IOrderService orderService;
    private final ReservationService reservationService;

    public CheckoutEndpoint(ICheckoutService checkoutService, IUserService userService, IOrderService orderService, ReservationService reservationService) {
        this.checkoutService = checkoutService;
        this.userService = userService;
        this.orderService = orderService;
        this.reservationService = reservationService;

    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('User')")
    @PostMapping
    public CheckoutDto createCheckout(@RequestBody CheckoutDto checkoutDto) {
        LOG.info("Create checkout data for email {}", checkoutDto.getEmail());
        return null;
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('User')")
    @PostMapping("/getPriceForSeats")
    public Map<Long, Float> getPriceForSeats(@RequestBody ReservationGroupDto reservationGroupDto) {
        return checkoutService.getPrice(reservationGroupDto);
    }
}

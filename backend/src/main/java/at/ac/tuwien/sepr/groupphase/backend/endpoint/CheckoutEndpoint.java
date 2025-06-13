package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutExistingDataDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ICheckoutService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/checkout")
public class CheckoutEndpoint {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ICheckoutService checkoutService;
    private final IUserService userService;

    public CheckoutEndpoint(ICheckoutService checkoutService, IUserService userService) {
        this.checkoutService = checkoutService;
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('User')")
    @GetMapping
    public CheckoutExistingDataDto getExistingCheckoutData(@RequestParam("email") String email) {
        LOG.info("Get existing checkout data for email {}", email);
        return checkoutService.getExistingCheckoutData(email);
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('User')")
    @PostMapping
    public CheckoutDto createCheckout(@RequestBody CheckoutDto checkoutDto) {
        LOG.info("Create checkout data for email {}", checkoutDto.getEmail());

        return null;
    }
}

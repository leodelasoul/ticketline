package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class CheckoutMapper {
    public Order toOrder(CheckoutDto checkoutDto) {
        return Order.builder()
            .city(checkoutDto.getCity())
            .country(checkoutDto.getCountry())
            .email(checkoutDto.getEmail())
            .firstName(checkoutDto.getFirstName())
            .lastName(checkoutDto.getLastName())
            .street(checkoutDto.getAddress())
            .zipCode(checkoutDto.getPostalCode())
            .build();
    }
}

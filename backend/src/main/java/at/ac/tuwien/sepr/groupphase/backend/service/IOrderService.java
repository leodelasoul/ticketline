package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CreateOrderDto;

public interface IOrderService {

    /**
     * Cancels given order.
     *
     * @param orderId id of an order that should be cancelled
     */
    void cancelOrder(long orderId);

    /**
     * Verifies that the person requesting order cancellation is the Owner of the Order.
     *
     * @param email   an authenticated Email, of person creating request.
     * @param orderId order id used to determine owner.
     * @return True when caller is owner of Order.
     */
    boolean verifyCaller(String email, Long orderId);

    CheckoutDto createOrder(CreateOrderDto createOrderDto);
}

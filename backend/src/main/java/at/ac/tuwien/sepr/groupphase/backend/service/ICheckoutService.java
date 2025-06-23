package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import java.util.Map;

public interface ICheckoutService {

    /**
     * Calculates the prices for all seats in the given reservation group, based on their sectors and the performance.
     *
     * @param reservationInfo the reservation group containing the seats and performance information
     * @return a map where the key is the seat ID and the value is the price for that seat
     */
    Map<Long, Float> getPrice(ReservationInfoDto reservationInfo);

    /**
     * Buys/reserves all tickets in the given reservation group for the user,
     * updating the reservation status to BOUGHT and creating a new order.
     *
     * @param checkoutDto the data required for the checkout, including personal data and reservation group
     * @return the ID of the created order
     */
    Long buyReservedTickets(CheckoutDto checkoutDto, String email);

    /**
     * Buys a single ticket (one seat) of a reservation group for the user,
     * updating only that reservation to BOUGHT and creating a new order.
     *
     * @param checkoutDto the data required for the checkout, including personal data, reservation group, and seat ID
     * @return the ID of the created order
     */
    Long buySingleTicket(CheckoutDto checkoutDto, String email);

    /**
     * Checks if the user with the given email address is authorized to access
     * the reservation with the specified reservation number.
     *
     * @param email             the email address of the user to check authorization for
     * @param reservationNumber the reservation number to verify
     * @return {true} if the reservation number belongs to the user, {false} otherwise
     */
    boolean verifyCaller(String email, Long reservationNumber);

}

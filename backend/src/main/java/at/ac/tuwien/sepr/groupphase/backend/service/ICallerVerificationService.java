package at.ac.tuwien.sepr.groupphase.backend.service;

public interface ICallerVerificationService {

    /**
     * Verifies that the person requesting order cancellation is the Owner of the Order.
     *
     * @param email   an authenticated Email, of person creating request.
     * @param orderId order id used to determine owner.
     * @return True when caller is owner of Order.
     */
    boolean verifyCallerWithOrder(String email, Long orderId);

    /**
     * Checks if the user with the given email address is authorized to access
     * the reservation with the specified reservation number.
     *
     * @param email             an authenticated Email, of person creating request
     * @param reservationNumber the reservation number to verify
     * @return {true} if the reservation number belongs to the user, {false} otherwise
     */
    boolean verifyCallerWithReservationNumber(String email, Long reservationNumber);

    /**
     * Verifies that the person requesting Ticket generation is the Owner of the Reservation.
     *
     * @param email         an authenticated Email, of person creating request
     * @param reservationId reservation id used to determine owner.
     * @return True when caller is owner of Reservation
     */
    boolean verifyCallerByReservation(String email, Long reservationId);

    /**
     * Verifies that the person requesting Ticket generation is the user for each reservation should be made.
     *
     * @param email  an authenticated Email, of person creating request
     * @param userId user id used to get email of user for which reservation is created
     * @return True, when caller is the same as user for which reservation is created
     */
    boolean verifyCallerWithUser(String email, Long userId);
}

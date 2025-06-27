package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;

public interface ITicketService {

    /**
     * Generates and gets the Ticket for given reservation.
     *
     * @param reservationId id of reservation for which ticket should be generated
     * @return generated ticket as pdf.
     */
    ImageDto generateSingleTicket(Long reservationId);

    /**
     * Generates and gets the Tickets for given order.
     *
     * @param orderId id of order for which tickets should be generated
     * @return generated tickets as one pdf.
     */
    ImageDto generateTicketsFromEntireOrder(Long orderId);
}

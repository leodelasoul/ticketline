package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithPerformanceAndStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface IReservationService {


    /**
     * Retrieves a paginated list of {@link ReservationGroupDto} objects for a user identified by their email.
     * Each {@code ReservationGroupDto} represents a group of reservations made by the user (cancelled, bought or for pickup)
     *
     * @param email    the email address of the user whose reservation groups are to be fetched; must not be null
     * @param pageable the pagination information, including page number, size, and sorting; must not be null
     * @return a {@link Page} of {@link ReservationGroupDto} objects belonging to the specified user
     */
    Page<ReservationGroupDto> getReservationGroupByUserId(String email, Pageable pageable);


    /**
     * Main service method for seat reservations and the initial step for checkout functionality.
     *
     * <p>This method handles the creation of new reservations or updates existing ones.
     * All reservations are grouped by the same performance and user. If the user already
     * has reservations for the specified performance, the new seats will be added to
     * the existing reservation with the same reservation number.</p>
     *
     * <p>If needed one can group the reservation number  by existing performance reservations for a specific user:
     * <pre>{@code
     * List<Reservation> existingReservation = this.reservationRepository
     *     .findByUserIdAndPerformanceId(seats.getFirst().getPerformanceId(), seats.getFirst().getUserId());
     * if (!existingReservation.isEmpty()) {
     *     reservationNumber = existingReservation.getFirst().getNumber();
     * }
     * }</pre>
     * </p>
     *
     * @param seats      the list of seats to be reserved, all belonging to the same performance
     * @param isCheckout flag indicating whether the reservation is part of checkout process
     * @return the number of seats successfully reserved or purchased
     * @throws ValidationException if validation fails (e.g., seats are already reserved)
     */
    int createReservation(List<SeatWithPerformanceAndStatusDto> seats, boolean isCheckout) throws ValidationException;


    /**
     * deletes a reservation in status pickup.
     *
     * @param reservations single or multiple seats
     * @return the amount of canceled seats
     */
    int delete(ReservationGroupDto reservations);
}

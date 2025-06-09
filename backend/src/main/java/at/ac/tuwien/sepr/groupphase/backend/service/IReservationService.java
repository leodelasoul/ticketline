package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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
}

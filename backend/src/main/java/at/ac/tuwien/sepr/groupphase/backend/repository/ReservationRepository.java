package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Reservation entity.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    /**
     * Finds a reservation by ID.
     *
     * @param id the reservation ID to search for
     * @return the reservation entity with the given ID
     */
    Reservation findReservationById(Long id);

    /**
     * Retrieves all reservations from the database.
     *
     * @return list of all reservations entities
     */
    List<Reservation> findAll();

    /**
     * Saves a reservation entity.
     *
     * @param reservation the reservation to save
     * @return the saved reservation entity
     */
    Reservation save(Reservation reservation);

    /**
     * Finds all reservation with given performance and seat id.
     *
     * @param performanceId id of performence
     * @param seatId        id of seat
     * @return List containing all reservations with given seat and performance id
     */
    List<Reservation> findReservationsByPerformanceIdAndSeatId(long performanceId, long seatId);

    /**
     * Removes Reservation with a given User.
     *
     * @param user to remove Reservations by
     */
    void removeReservationByUser(@NotNull(message = "user can't be null") User user);
}

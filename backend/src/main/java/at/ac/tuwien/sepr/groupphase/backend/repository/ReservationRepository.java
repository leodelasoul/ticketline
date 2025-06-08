package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceReservationDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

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

    List<Reservation> findReservationsByOrder(Order order);

    @Query("""
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceReservationDetailDto(
        r.seat.sector.id,
        r.performance.id,
        p.startTime,
        a.name)
        FROM Reservation r
        JOIN r.performance p
        JOIN p.artist a
        WHERE r.id = :reservation
        """)
    InvoiceReservationDetailDto findReservationDetail(@Param("reservation") Long id);

    @Query("""
        SELECT o
        FROM Reservation r
        JOIN Order o On r.order = o
        JOIN User u ON r.user = u
        WHERE u.email = :email
        """)
    List<Order> findOrderByUserEmail(@Param("email") String email);

    @Modifying
    @Transactional
    @Query("""
        UPDATE Reservation r SET r.status = 'CANCELLED' WHERE r.order.id = :order_id
        """)
    void updateReservationStatusByOrderId(@Param("order_id") long orderId);

    @Query("""
        SELECT CASE WHEN EXISTS (
        SELECT r
        FROM Reservation r
        WHERE r.id = :reservationId AND r.status = 'BOUGHT'
        )
        THEN CAST(1 AS boolean)
        ELSE CAST(0 AS boolean ) END
        """)
    boolean existTicketBought(@Param("reservationId") Long reservationId);

    @Query("""
        SELECT CASE WHEN EXISTS (
        SELECT r
        FROM Reservation r
        WHERE r.order.id = :orderId AND r.status = 'BOUGHT'
        )
        THEN CAST(1 AS boolean)
        ELSE CAST(0 AS boolean ) END
        """)
    boolean existTicketBoughtByOrderId(@Param("orderId") Long orderId);

    List<Reservation> findReservationsByOrderId(Long orderId);

    @Query("""
          SELECT DISTINCT r.number
          FROM Reservation r
          WHERE r.user.email = :email
          ORDER BY r.number
        """)
    Page<Long> findDistinctReservationNumbersByUserEmail(
        @Param("email") String email,
        Pageable pageable
    );


    @Query("""
            SELECT r
            FROM Reservation r
              JOIN FETCH r.performance perf
              JOIN FETCH perf.event evt
              JOIN FETCH perf.artist art
              JOIN FETCH evt.venue ven
              JOIN FETCH r.seat seat
              JOIN FETCH seat.sector sect
            WHERE r.user.email = :email
              AND r.number IN :numbers
            ORDER BY r.number
        """)
    List<Reservation> findAllByUserEmailAndReservationNumber(
        @Param("email") String email,
        @Param("numbers") List<Long> numbers
    );



}

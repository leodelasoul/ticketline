package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceReservationDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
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

    //TODO: COmment
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO reservations (number, status, date, performance_id, seat_id, user_id)
            VALUES (?, ?, ?, ?, ?, ?)
        """, nativeQuery = true)
    int save(Long number, String status, LocalDateTime date, Long performanceId, Long seatId, Long userId);

    /**
     * Finds all reservation with given performance and seat id.
     *
     * @param performanceId id of performence
     * @param seatId        id of seat
     * @return List containing all reservations with given seat and performance id
     */
    List<Reservation> findReservationsByPerformanceIdAndSeatId(long performanceId, long seatId);

    List<Reservation> findReservationByPerformanceIdAndUserIdAndStatus(long performanceId, Long userId, ReservationStatus status);

    /**
     * Finds all reservations associated with the specified order.
     *
     * @param order the order for which to find reservations; must not be null
     * @return a list of reservations linked to the given order
     */
    List<Reservation> findReservationsByOrder(Order order);

    /**
     * Finds all reservations that are linked to a specific order by ID.
     *
     * @param orderId the ID of the order
     * @return a list of reservations associated with the given order ID
     */
    List<Reservation> findReservationsByOrderId(Long orderId);

    /**
     * Retrieves reservation detail information used for invoice generation.
     *
     * @param id the ID of the reservation to retrieve details for
     * @return an {@link InvoiceReservationDetailDto} containing sector ID, performance ID, start time, and artist name
     */
    @Query("""
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.InvoiceReservationDetailDto(
        r.seat.sector.id,
        r.performance.id,
        e.name,
        p.startTime,
        a.name)
        FROM Reservation r
        JOIN r.performance p
        JOIN p.artist a
        JOIN p.event e
        WHERE r.id = :reservation
        """)
    InvoiceReservationDetailDto findReservationDetail(@Param("reservation") Long id);

    /**
     * Checks whether a reservation with the given ID exists and has the status 'BOUGHT'.
     *
     * @param reservationId the ID of the reservation to check
     * @return true if the reservation exists and is 'BOUGHT'; false otherwise
     */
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


    /**
     * Checks whether any reservation associated with the given order ID has the status 'BOUGHT'.
     *
     * @param orderId the ID of the order to check
     * @return true if any reservation in the order is 'BOUGHT'; false otherwise
     */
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


    /**
     * Retrieves a paginated list of distinct reservation numbers for a user, ordered by reservation number.
     *
     * @param email    the email address of the user
     * @param pageable pagination information
     * @return a page of distinct reservation numbers associated with the user
     */
    @Query("""
          SELECT r.number
          FROM Reservation r
          WHERE r.user.email = :email AND r.status != 'PENDING'
          GROUP BY r.number
          ORDER BY MAX(r.date) DESC
        """)
    Page<Long> findDistinctReservationNumbersByUserEmail(
        @Param("email") String email,
        Pageable pageable
    );


    /**
     * Retrieves all reservations for a user by email, filtered by a list of reservation numbers.
     * Additionally, fetches related performance, event, artist, venue, seat, and sector details.
     *
     * @param email   the email of the user
     * @param numbers the list of reservation numbers to filter by
     * @return a list of {@link Reservation} entities matching the user email and reservation numbers
     */
    @Query("""
        SELECT r
        FROM Reservation r
        WHERE r.user.email = :email
          AND r.number IN :numbers
        ORDER BY r.date DESC
        """)
    @EntityGraph(attributePaths = {
        "performance",
        "performance.event",
        "performance.artist",
        "performance.event.venue",
        "seat",
        "seat.sector"
    })
    List<Reservation> findAllByUserEmailAndReservationNumber(
        @Param("email") String email,
        @Param("numbers") List<Long> numbers
    );


    /**
     * Updates the reservation status to 'CANCELLED' for all reservations belonging to the specified order.
     *
     * @param orderId the ID of the order whose reservations should be cancelled
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Reservation r SET r.status = 'CANCELLED' WHERE r.order.id = :order_id
        """)
    void updateReservationStatusByOrderId(@Param("order_id") long orderId);

    /**
     * Updates the status and order ID of all reservations with the given reservation number.
     *
     * @param status            the new status to set for the reservations
     * @param orderId           the order ID to assign to the reservations
     * @param reservationNumber the reservation number identifying the reservations to update
     * @param email             the email of the user is used to verify the user
     */
    @Modifying
    @Query("""
        UPDATE Reservation r
                SET r.status = :status, r.order.id = :orderId
                WHERE r.number = :reservationNumber AND r.user.email = :email
        """)
    void updateReservationToBought(@Param("status") ReservationStatus status, @Param("orderId") Long orderId, @Param("reservationNumber") Long reservationNumber, @Param("email") String email);

    /**
     * Updates the status, order ID, and reservation number for a single reservation identified by seat ID and reservation number.
     *
     * @param status            the new status to set for the reservation
     * @param orderId           the order ID to assign to the reservation
     * @param reservationNumber the reservation number identifying the reservation to update
     * @param seatId            the ID of the seat associated with the reservation to update
     * @param email             the email is used to verify the user
     * @param performanceId     the performanceId for of the given seat
     */
    @Modifying
    @Query(value = """
        UPDATE Reservation r
           SET r.status = :status, r.order.id = :orderId, r.number = :reservationNumber
           WHERE r.seat.id = :seatId AND r.user.email = :email AND r.performance.id = :performanceId
        """)
    void updateSingleReservationToBought(
        @Param("status") ReservationStatus status,
        @Param("orderId") Long orderId,
        @Param("reservationNumber") Long reservationNumber,
        @Param("seatId") Long seatId,
        @Param("email") String email,
        @Param("performanceId") Long performanceId
    );

    /**
     * Finds Reservation with highest ReservationNumber.
     *
     * @return highest ReservationNumber
     */
    @Query("SELECT MAX(number) FROM Reservation")
    Long findMaxReservationNumber();

    //TODO: Comment
    int deleteAllByNumber(Long number);

    //TODO: Comment
    boolean existsByNumber(Long number);

    /**
     * Deletes reservation with given reservation number and status.
     *
     * @param number reservation number of reservations to delete
     * @param status reservation status of reservations to delete
     */
    void deleteByNumberAndStatus(Long number, ReservationStatus status);

    /**
     * Deletes reservation with given performance and status.
     *
     * @param status      reservation status of reservations to delete
     * @param performance performance of reservations to delete
     */
    void deleteByStatusAndPerformance(ReservationStatus status, Performance performance);

    /**
     * Finds all reservations with given user and reservation number.
     *
     * @param user   user of reservations to retrieve
     * @param number reservation number of reservations to retrieve
     * @return list of reservations with given user and reservation number
     */
    List<Reservation> findReservationsByUserAndNumber(User user, Long number);

    /**
     * Deletes all reservations with given status.
     *
     * @param status status of reservations to delete
     */
    void deleteReservationsByStatus(ReservationStatus status);

    /**
     * Retrieves User email for given reservation number.
     *
     * @param reservationNumber reservation number for which email should be retrieved
     * @return retrieved email
     */
    @Query(
        """
                SELECT u.email
                FROM Reservation r JOIN User u ON r.user = u
                WHERE r.number = :number
                GROUP BY u.email
            """
    )
    String findEmailByReservationNumber(@Param("number") Long reservationNumber);

    /**
     * Retrieves User email for given order id.
     *
     * @param orderId order id for which email should be retrieved
     * @return retrieved email
     */
    @Query(
        """
                SELECT u.email
                FROM Reservation r JOIN User u ON r.user = u
                WHERE r.order.id = :orderId
                GROUP BY u.email
            """
    )
    String findEmailByOrderId(@Param("orderId") Long orderId);
}
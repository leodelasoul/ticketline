package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TopEventDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Repository for Event entity.
 */
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    /**
     * Finds an event by ID.
     *
     * @param id the event ID to search for
     * @return the event entity with the given ID
     */
    Event findEventById(Long id);

    /**
     * Retrieves all events from the database.
     *
     * @return list of all event entities
     */
    List<Event> findAll();

    /**
     * Saves an event entity.
     *
     * @param event the event to save
     * @return the saved event entity
     */
    Event save(Event event);


    /**
     * Get a List of upcoming events.
     *
     * @return all events with upcoming performances
     */
    @Query("""
            SELECT e
            FROM Event e
            JOIN e.performances p
            WHERE p.startTime > CURRENT_TIMESTAMP
            GROUP BY e
            ORDER BY MIN(p.startTime), e.id
        """)
    Page<Event> findUpcomingSortedByFirstPerformance(Pageable pageable);


    /**
     * Searches for events matching optional filters such as name, type, date range, and price range.
     * Returns a paginated list of matching events, including performance and pricing metadata.
     *
     * @param searchTerm      Optional text to search in event name or description (case-insensitive).
     * @param type            Optional filter by event type.
     * @param dateAfter       Optional filter to include only performances after this date.
     * @param dateBefore      Optional filter to include only performances before this date.
     * @param priceLowerThan  Optional filter to include events with at least one price below this price.
     * @param priceHigherThan Optional filter to include events with at least one price above this price.
     * @param pageable        Pagination and sorting information.
     * @return A page of {@link EventListDto} representing the filtered events.
     */
    @Query("""
                SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto(
            e.id,
            e.name,
            e.description,
            e.type,
            e.image,
            MIN(pr.price),
            MIN(p.startTime),
            MAX(p.startTime),
            COUNT(distinct p.id),
            e.venue.city,
            e.venue.name
        )
                FROM Event e
                JOIN e.performances p
                JOIN p.prices pr
                WHERE (:searchTerm IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                        LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                        LOWER(e.venue.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                        LOWER(e.venue.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
                AND (:type IS NULL OR e.type = :type)
                AND (:onlyUpcoming IS NULL OR :onlyUpcoming = FALSE OR p.startTime >= CURRENT_TIMESTAMP)
                AND (:dateAfter IS NULL OR p.startTime >= :dateAfter)
                AND (:dateBefore IS NULL OR p.startTime <= :dateBefore)
                AND (:priceLowerThan IS NULL OR pr.price < :priceLowerThan)
                AND (:priceHigherThan IS NULL OR pr.price > :priceHigherThan)
                GROUP BY e
                ORDER BY MIN(p.startTime), e.id
        """)
    Page<EventListDto> searchEventsPage(@Param("searchTerm") String searchTerm,
                                        @Param("type") EventType type,
                                        @Param("dateAfter") LocalDateTime dateAfter,
                                        @Param("dateBefore") LocalDateTime dateBefore,
                                        @Param("priceLowerThan") Double priceLowerThan,
                                        @Param("priceHigherThan") Double priceHigherThan,
                                        @Param("onlyUpcoming") Boolean onlyUpcoming,
                                        Pageable pageable);

    /**
     * Retrieves a paginated list of upcoming events (those with at least one future performance),
     * including event details, price range, and performance time range.
     *
     * @param pageable Pagination and sorting configuration.
     * @return A page of {@link EventListDto} containing upcoming events sorted by earliest performance date.
     */
    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto(
                e.id,
                e.name,
                e.description,
                e.type,
                e.image,
                MIN(pr.price),
                MIN(p.startTime),
                MAX(p.startTime),
                COUNT(distinct p.id),
                e.venue.city,
                e.venue.name
            )
            FROM Event e
            JOIN e.performances p
            JOIN p.prices pr
            WHERE p.startTime > CURRENT_TIMESTAMP
            GROUP BY e.id, e.name, e.description, e.type, e.image, e.venue.city, e.venue.name
            ORDER BY MIN(p.startTime), e.id
        """)
    Page<EventListDto> findUpcomingEvents(Pageable pageable);


    /**
     * Retrieves the top 10 best-selling events of a specific type within a given date range,
     * based on the number of 'BOUGHT' reservations. Includes metadata like first performance and image presence.
     *
     * @param eventType The type of events to include (e.g., CONCERT, MOVIE).
     * @param startDate The start of the performance date range to consider.
     * @param endDate   The end of the performance date range to consider.
     * @param pageable  Pageable object to control sorting and limit (should be PageRequest.of(0, 10)).
     * @return A list of {@link TopEventDto} representing the top-selling events.
     */
    @Query("""
        SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TopEventDto(
            e.id,
            e.name,
            e.type,
            e.image,
            COUNT(DISTINCT r),
            MIN(pr.price)
        )
        FROM Event e
        JOIN e.performances p
        JOIN p.reservations r
        JOIN p.prices pr
        WHERE r.status = ReservationStatus.BOUGHT
          AND (:eventType IS NULL OR e.type = :eventType)
          AND p.startTime BETWEEN :startDate AND :endDate
        GROUP BY e.id, e.name, e.type, e.image
        ORDER BY COUNT(DISTINCT r) DESC
        """)
    List<TopEventDto> findTopTenBestSellingEventsByMonth(
        @Param("eventType") EventType eventType,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

}
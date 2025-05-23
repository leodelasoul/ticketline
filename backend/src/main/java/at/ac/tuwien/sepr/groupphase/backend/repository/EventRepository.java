package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Event entity.
 */
public interface EventRepository extends JpaRepository<Event, Long> {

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


    @Query("""
            SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto(
        CAST(e.id AS long),
        CAST(e.name AS string),
        CAST(e.description AS string),
        e.type,
        e.image,
        CAST(MIN(pr.price) AS float),
        CAST(MIN(p.startTime) AS java.time.LocalDateTime),
        CAST(MAX(p.startTime) AS java.time.LocalDateTime),
        COUNT(distinct p.id),
        CAST(e.venue.city AS string),
        CAST(e.venue.name AS string)
    )
            FROM Event e
            JOIN e.performances p
            JOIN p.prices pr
            WHERE (:searchTerm IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                    LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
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



    @Query("""
    SELECT new at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto(
        CAST(e.id AS long),
        CAST(e.name AS string),
        CAST(e.description AS string),
        e.type,
        e.image,
        CAST(MIN(pr.price) AS float),
        CAST(MIN(p.startTime) AS java.time.LocalDateTime),
        CAST(MAX(p.startTime) AS java.time.LocalDateTime),
        COUNT(distinct p.id),
        CAST(e.venue.city AS string),
        CAST(e.venue.name AS string)
    )
    FROM Event e
    JOIN e.performances p
    JOIN p.prices pr
    WHERE p.startTime > CURRENT_TIMESTAMP
    GROUP BY e.id, e.name, e.description, e.type, e.image, e.venue.city, e.venue.name
    ORDER BY MIN(p.startTime), e.id
""")
    Page<EventListDto> findUpcomingEvents(Pageable pageable);


}
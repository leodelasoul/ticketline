package at.ac.tuwien.sepr.groupphase.backend.repository;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Performance entity.
 */
public interface PerformanceRepository extends JpaRepository<Performance, Long> {

    /**
     * Finds a performance by ID.
     *
     * @param id the performance ID to search for
     * @return the performance entity with the given ID
     */
    Performance findPerformanceById(Long id);

    /**
     * Retrieves all performances from the database.
     *
     * @return list of all performance entities
     */
    List<Performance> findAll();

    /**
     * Saves a performance entity.
     *
     * @param performance the performance to save
     * @return the saved performance entity
     */
    Performance save(Performance performance);

    /**
     * Finds all performances associated with a specific event.
     *
     * @param eventId the ID of the event for which performances should be retrieved
     * @return a list of performances linked to the given event ID
     */
    @Query("SELECT p FROM Performance p WHERE p.event.id = :eventId")
    List<Performance> findByEventId(@Param("eventId") Long eventId);

    //TODO: Comment
    @Query("""
            SELECT DISTINCT p
            FROM Performance p
            LEFT JOIN FETCH p.prices
            WHERE p.id IN :performanceIds
        """)
    List<Performance> fetchPerformancesWithPrices(@Param("performanceIds") List<Long> performanceIds);


    /**
     * Finds all performances associated with a specific event.
     *
     * @param event the event for which performances should be retrieved
     * @return a list of performances linked to the given event
     */
    List<Performance> getPerformanceByEvent(Event event);

    //TODO: Comment
    @Query(value = """
        SELECT COUNT(*)
        FROM performances p
        WHERE (
          (:startTime >= p.start_time AND :startTime <= DATEADD('MINUTE', p.duration, p.start_time))
          OR (:endTime >= p.start_time AND :endTime <= DATEADD('MINUTE', p.duration, p.start_time))
        )
        """, nativeQuery = true)
    int countConflictingPerformances(@Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);

    /**
     * Gets all performances that are before certain time.
     *
     * @param startTimeBefore time before which the Performances need to start
     * @return list of performances that start before given time
     */
    List<Performance> findPerformanceByStartTimeBefore(LocalDateTime startTimeBefore);

    /**
     * Gets all performances that are after certain time.
     *
     * @param startTimeAfter time after which the Performances need to start
     * @return list of performances that start after given time
     */
    List<Performance> findPerformanceByStartTimeAfter(LocalDateTime startTimeAfter);
}

package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;

/**
 * Repository for Stage entity.
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

    /**
     * Find all stages associated with a specific venue.
     *
     * @param venueId the ID of the venue
     * @return list of stages belonging to the venue
     */
    List<Stage> findAllByVenueId(Long venueId);

    /**
     * Finds a stage by ID.
     *
     * @param id the stage ID to search for
     * @return the stage entity with the given ID
     */
    Stage findStageById(Long id);

    /**
     * Retrieves all stages from the database.
     *
     * @return list of all stage entities
     */
    @Override
    @NonNull
    List<Stage> findAll();

    /**
     * Saves a stage entity.
     *
     * @param stage the stage to save
     * @return the saved stage entity
     */
    @Override
    @NonNull
    <S extends Stage> S save(@NonNull S stage);

    /**
     * Finds a stage by ID with all its seats eagerly loaded.
     * This is useful for retrieving a complete stage with all its related data
     * for detailed views.
     *
     * @param id the stage ID to search for
     * @return an Optional containing the stage with seats if found, or empty if not found
     */
    @Query("SELECT DISTINCT s FROM Stage s LEFT JOIN FETCH s.seats WHERE s.id = :id")
    Optional<Stage> findStageWithSectorsAndSeatsById(@Param("id") Long id);

    /**
     * Finds the stage associated with a performance, including all its sectors, seats, and related reservations.
     * This query fetches all the necessary data in a single database call.
     *
     * @param performanceId the performance ID to get the stage and reservations for
     * @return an Optional containing the stage with all related data if found, or empty if not found
     */
    @Query(
        "SELECT DISTINCT s FROM Stage s "
            + "JOIN Performance p ON p.stage.id = s.id "
            + "LEFT JOIN FETCH s.seats seat "
            + "LEFT JOIN FETCH seat.sector sector "
            + "LEFT JOIN FETCH sector.prices price "
            + "LEFT JOIN FETCH seat.reservations res "
            + "LEFT JOIN FETCH price.performance perf "
            + "WHERE p.id = :performanceId "
            + "AND (res.performance.id = :performanceId OR res.performance.id IS NULL) "
            + "AND (price.performance.id = :performanceId OR price.performance.id IS NULL)")
    Optional<Stage> findStageWithSeatsAndReservationsByPerformanceId(@Param("performanceId") Long performanceId);
}
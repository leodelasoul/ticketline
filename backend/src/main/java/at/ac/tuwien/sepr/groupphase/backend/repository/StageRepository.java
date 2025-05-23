package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

import java.util.List;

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
}

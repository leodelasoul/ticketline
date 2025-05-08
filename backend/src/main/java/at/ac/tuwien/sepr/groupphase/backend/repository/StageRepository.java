package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Stage entity.
 */
public interface StageRepository extends JpaRepository<Stage, Long> {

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
    List<Stage> findAll();

    /**
     * Saves a stage entity.
     *
     * @param stage the stage to save
     * @return the saved stage entity
     */
    Stage save(Stage stage);
}

package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;

import java.util.List;

/**
 * Repository for Sector entity.
 */
public interface SectorRepository extends JpaRepository<Sector, Long> {
    /**
     * Finds a sector by ID.
     *
     * @param id the sector ID to search for
     * @return the sector entity with the given ID
     */
    Sector findSectorById(Long id);

    /**
     * Retrieves all sectors from the database.
     *
     * @return list of all sectors entities
     */
    @Override
    @NonNull
    List<Sector> findAll();

    /**
     * Saves a sector entity.
     *
     * @param sector the sector to save
     * @return the saved sector entity
     */
    @Override
    @NonNull
    <S extends Sector> S save(@NonNull S sector);
    
    /**
     * Finds all sectors with a specific stage through seats, eagerly loading the seats.
     * Because there's no direct relationship between Stage and Sector,
     * a join through the Seat entity is used.
     *
     * @param stageId the ID of the stage to find sectors for
     * @return list of distinct sectors that have seats in the specified stage
     */
    @Query("SELECT DISTINCT s FROM Sector s JOIN FETCH s.seats seat WHERE seat.stage.id = :stageId")
    List<Sector> findByStageId(@Param("stageId") Long stageId);
}
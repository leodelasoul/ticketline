package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import org.springframework.data.jpa.repository.JpaRepository;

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
    List<Sector> findAll();

    /**
     * Saves a sector entity.
     *
     * @param sector the sector to save
     * @return the saved sector entity
     */
    Sector save(Sector sector);
}

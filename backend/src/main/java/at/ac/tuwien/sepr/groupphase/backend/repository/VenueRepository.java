package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

import java.util.List;

/**
 * Repository for Venue entity.
 */
public interface VenueRepository extends JpaRepository<Venue, Long> {
    /**
     * Finds a venue by ID.
     *
     * @param id the venue ID to search for
     * @return the venue entity with the given ID
     */
    Venue findVenueById(Long id);

    /**
     * Retrieves all venues from the database.
     *
     * @return list of all venues entities
     */
    @Override
    @NonNull
    List<Venue> findAll();

    /**
     * Saves an venue entity.
     *
     * @param venue the venue to save
     * @return the saved venue entity
     */
    @Override
    @NonNull
    <S extends Venue> S save(@NonNull S venue);
}

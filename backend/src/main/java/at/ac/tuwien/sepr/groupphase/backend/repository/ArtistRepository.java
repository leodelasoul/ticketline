package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Artist entity.
 */
public interface ArtistRepository extends JpaRepository<Artist, Long> {
    /**
     * Finds an artist by ID.
     *
     * @param id the artist ID to search for
     * @return the artist entity with the given ID
     */
    Artist findArtistById(Long id);

    /**
     * Retrieves all artists from the database.
     *
     * @return list of all artist entities
     */
    List<Artist> findAll();

    /**
     * Saves an artist entity.
     *
     * @param artist the artist to save
     * @return the saved artist entity
     */
    Artist save(Artist artist);

}

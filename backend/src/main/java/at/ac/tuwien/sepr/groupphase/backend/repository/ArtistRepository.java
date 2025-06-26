package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import java.util.List;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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


    /**
     * returns a list of filtered artist.
     *
     * @param searchTerm to search in the name of artists
     * @return list of matching artists
     */
    @Query("""
        SELECT a FROM Artist a WHERE (:searchTerm IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
        """)
    List<Artist> search(@Param("searchTerm") String searchTerm);

}

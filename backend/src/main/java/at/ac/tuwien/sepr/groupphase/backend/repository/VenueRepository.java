package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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


    /**
     * returns list of filtered venues.
     *
     * @param searchTerm to search the venues name, city, street, country and zipcode with.
     * @return list of found venues
     */
    @Query("""
        SELECT v FROM Venue v WHERE (:searchTerm IS NULL OR LOWER(v.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                                LOWER(v.street) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                                LOWER(v.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                                LOWER(v.country) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                                LOWER(v.zipCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
        """)
    List<Venue> search(@Param("searchTerm") String searchTerm);
}

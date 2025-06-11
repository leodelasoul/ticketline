package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.PriceId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Price entity.
 */
public interface PriceRepository extends JpaRepository<Price, Long> {
    /**
     * Finds a price by PriceID.
     *
     * @param id the PriceID object to search for
     * @return the Price entity with the given PriceID
     */
    Price findPriceById(PriceId id);

    /**
     * Retrieves all prices from the database.
     *
     * @return list of all price entities
     */
    List<Price> findAll();

    /**
     * Saves a price entity.
     *
     * @param price the price to save
     * @return the saved price entity
     */
    Price save(Price price);

}

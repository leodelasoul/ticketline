package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.PriceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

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

    @Query("""
    SELECT p FROM Price p
        WHERE p.sector.id in :sectorIds
            AND p.performance.id in :performanceId
        """)
    List<Price> findBySectorIdAndPerformanceID(@Param("sectorIds") List<Long> sectorId, @Param("performanceId") Long performanceID);
}

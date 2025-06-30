package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.PriceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    /**
     * Finds all prices for the given sector IDs and a performance ID.
     *
     * @param sectorId      the list of sector IDs to filter by
     * @param performanceID the performance ID to filter by
     * @return a list of {@link Price} entities matching the provided sector IDs and performance ID
     */
    @Query("""
        SELECT p FROM Price p
            WHERE p.sector.id in :sectorIds
                AND p.performance.id in :performanceId
        """)
    List<Price> findBySectorIdAndPerformanceID(@Param("sectorIds") List<Long> sectorId, @Param("performanceId") Long performanceID);

    /**
     * Retrieves seat IDs and their corresponding prices for a given performance.
     *
     * @param seatIds       List of seat IDs to query.
     * @param performanceId ID of the performance.
     * @return A list of Object arrays where each array contains a seat ID and its price.
     */
    @Query("""
            SELECT s.id, p.price
            FROM Seat s
            JOIN s.sector sec
            JOIN Price p ON p.sector = sec AND p.performance.id = :performanceId
            WHERE s.id IN :seatIds
        """)
    List<Object[]> findSeatIdAndPriceBySeatIdsAndPerformance(
        @Param("seatIds") List<Long> seatIds,
        @Param("performanceId") Long performanceId
    );


    /**
     * Gets the lowest and highest costing prices.
     *
     * @return a list of minimum and maximum price found in the database
     */
    @Query("""
        SELECT p.price
          FROM Price p
         WHERE p.price = (SELECT MIN(min.price) FROM Price min)
            OR p.price = (SELECT MAX(max.price) FROM Price max)
         ORDER BY p.price ASC
        """)
    List<Float> findGlobalMinMaxPrices();
}

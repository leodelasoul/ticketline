package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Repository for Seat entity.
 */
public interface SeatRepository extends JpaRepository<Seat, Long> {

    /**
     * Finds a seat by ID.
     *
     * @param id the seat ID to search for
     * @return the seat entity with the given ID
     */
    Seat findSeatById(Long id);

    /**
     * Retrieves all seats from the database.
     *
     * @return list of all seat entities
     */
    List<Seat> findAll();

    /**
     * Saves a seat entity.
     *
     * @param seat the seat to save
     * @return the saved seat entity
     */
    Seat save(Seat seat);

    /**
     * Finds Seat with given Row, Column, and StageId.
     *
     * @param stageId      id of Stage
     * @param rowNumber    row number of Seat
     * @param columnNumber column number of Seat
     * @return Seat with given row, column numbers, and stage id
     */
    Seat findSeatByStageIdAndRowNumberAndColumnNumber(Long stageId, Integer rowNumber, Integer columnNumber);


    @Query("""
        SELECT s
        FROM Seat s
        WHERE s.sector.name IN :sectorNames
                AND s.id IN :seatIds
        """)
    List<Seat> findSeatIdToSectorId(@Param("sectorNames") List<String> sectorNames, @Param("seatIds") List<Long> seatIds);

    /**
     * Finds sectors used in stages.
     *
     * @param stageId id of stage to find used sectors
     * @return List of sectors used in stage
     */
    @Query("""
        SELECT seat.sector FROM Seat seat WHERE seat.stage.id = :stage_id  GROUP BY seat.sector
        """)
    List<Sector> findUsedSectors(@Param("stage_id") Long stageId);
}
package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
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



}

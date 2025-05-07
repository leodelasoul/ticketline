package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Event entity.
 */
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Finds an event by ID.
     *
     * @param id the event ID to search for
     * @return the event entity with the given ID
     */
    Event findEventById(Long id);

    /**
     * Retrieves all events from the database.
     *
     * @return list of all event entities
     */
    List<Event> findAll();

    /**
     * Saves an event entity.
     *
     * @param event the event to save
     * @return the saved event entity
     */
    Event save(Event event);
}

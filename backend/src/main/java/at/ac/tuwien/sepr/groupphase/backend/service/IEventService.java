package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TopEventDto;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IEventService {

    /**
     * Retrieves an image associated with a performance or event by its unique identifier.
     *
     * @param id The ID of the entity whose image is requested.
     * @return An {@link ImageDto} containing the image data and MIME type, or null if not found.
     */
    ImageDto getImageById(Long id);


    /**
     * Searches for events based on various optional criteria such as name, type, date range, and price range.
     *
     * @param searchParameters The filtering criteria encapsulated in an {@link EventSearchDto}.
     * @param pageable         The pagination and sorting configuration.
     * @return A {@link Page} of {@link EventListDto} matching the search criteria.
     */
    Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable);

    /**
     * Retrieves the top 10 best-selling events of a specified type within the given month.
     * If the specified month is before the current month, the year is set to next years.
     *
     * @param monthName The full name of the month
     * @param eventType The event type to filter by
     * @return A list of {@link TopEventDto} representing the top-selling events in that month.
     * @throws IllegalArgumentException If the month name is invalid.
     */
    List<TopEventDto> getTopTenEvents(String monthName, EventType eventType);

    /**
     * Get detailed information about a specific event by its ID.
     *
     * @param id the ID of the event to retrieve
     * @return detailed event information as EventDetailDto
     * @throws NotFoundException if no event with the given ID exists
     */
    EventDetailDto getEventById(Long id);
}
   
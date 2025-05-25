package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IEventService {

    /**
     * Get image data for an event by its ID.
     *
     * @param id the ID of the event
     * @return the image data as ImageDto
     */
    ImageDto getImageById(Long id);

    /**
     * Get a page of upcoming events.
     *
     * @param pageable pagination information
     * @return a page of event list DTOs
     */
    Page<EventListDto> getUpcomingEventsPage(Pageable pageable);

    /**
     * Search for events based on search parameters.
     *
     * @param searchParameters the search criteria
     * @param pageable pagination information
     * @return a page of event list DTOs matching the search criteria
     */
    Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable);
    
    /**
     * Get detailed information about a specific event by its ID.
     *
     * @param id the ID of the event to retrieve
     * @return detailed event information as EventDetailDto
     * @throws NotFoundException if no event with the given ID exists
     */
    EventDetailDto getEventById(Long id);
}
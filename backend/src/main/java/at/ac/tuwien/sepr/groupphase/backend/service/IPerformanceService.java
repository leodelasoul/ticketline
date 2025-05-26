package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;

import java.util.List;

public interface IPerformanceService {

    /**
     * Get the image for a performance by its ID.
     *
     * @param id the ID of the performance
     * @return the image data transfer object
     */
    ImageDto getImageById(Long id);

    /**
     * Gets detailed information about all performances associated with a specific event.
     *
     * @param eventId the ID of the event for which to retrieve performances
     * @return a list of detailed performance DTOs for the given event
     */
    List<PerformanceDetailDto> getPerformancesByEventId(Long eventId);
}
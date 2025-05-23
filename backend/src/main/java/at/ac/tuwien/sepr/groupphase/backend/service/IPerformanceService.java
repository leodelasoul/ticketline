package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;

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
     * Get all performances for a specific event.
     *
     * @param eventId the ID of the event
     * @return list of minimal performance DTOs for the event
     */
    List<PerformanceMinimalDto> getPerformancesByEventId(Long eventId);
}
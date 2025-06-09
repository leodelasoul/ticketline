package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;

import java.util.List;

public interface IStageService {

    /**
     * Find all stages associated with a specific venue.
     *
     * @param venueId the ID of the venue
     * @return list of stages belonging to the venue
     * @throws NotFoundException if the venue with the given ID does not exist
     */
    List<StageDetailDto> getStagesByVenueId(Long venueId) throws NotFoundException;

    /**
     * Get a stage by its ID.
     *
     * @param id the ID of the stage to get
     * @return the stage with the given ID
     * @throws NotFoundException if the stage with the given ID does not exist
     */
    StageDetailDto getStageById(Long id) throws NotFoundException;

    /**
     * Get all stages.
     *
     * @return list of all stages
     */
    List<StageDetailDto> getAllStages();

    /**
     * Get a stage by ID with all its sectors and seats.
     *
     * @param id the ID of the stage to get
     * @return the stage with all sectors and seats
     * @throws NotFoundException if the stage with the given ID does not exist
     */
    StageWithSectorsAndSeatsDto getStageWithSectorsAndSeats(Long id);
    
    /**
     * Get the stage associated with a performance, including all sectors and seats with their reservation status.
     *
     * @param performanceId the ID of the performance to get the stage and seat reservations for
     * @return the stage DTO with all sectors and seats including reservation status
     * @throws org.springframework.web.server.ResponseStatusException with HTTP status 404 if performance is not found
     */
    StageWithSectorsAndSeatsStatusDto getStageWithSeatsStatusByPerformance(Long performanceId);
}
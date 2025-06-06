package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;

import java.util.List;

/**
 * Service for managing stage entities.
 */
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
}
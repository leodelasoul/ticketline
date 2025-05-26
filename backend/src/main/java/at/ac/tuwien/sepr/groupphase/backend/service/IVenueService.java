package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;

import java.util.List;

/**
 * Service for managing venues.
 */
public interface IVenueService {

    /**
     * Get all venues.
     *
     * @return list of all venues
     */
    List<VenueDto> getAllVenues();

    /**
     * Get a venue by ID.
     *
     * @param id the ID of the venue to get
     * @return the venue with the given ID
     * @throws NotFoundException if the venue is not found
     */
    VenueDto getVenueById(Long id) throws NotFoundException;

    /**
     * Update a venue.
     *
     * @param venueDto the venue to update
     * @return the updated venue
     * @throws NotFoundException   if the venue is not found
     * @throws ValidationException if the venue data is invalid
     */
    VenueDto updateVenue(VenueDto venueDto) throws NotFoundException;
}
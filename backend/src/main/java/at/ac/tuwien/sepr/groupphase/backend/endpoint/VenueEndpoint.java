package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IVenueService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StageService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping("/api/v1/venue")
public class VenueEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IVenueService venueService;
    private final StageService stageService;

    public VenueEndpoint(IVenueService venueService, StageService stageService) {
        this.venueService = venueService;
        this.stageService = stageService;
    }

    /**
     * Get all venues if authorized as admin.
     *
     * @return list of all venue DTOs
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<VenueDto>> getAllVenues() {
        LOGGER.info("GET /api/v1/venue");
        List<VenueDto> venues = venueService.getAllVenues();
        return ResponseEntity.ok(venues);
    }

    /**
     * Get a specific venue by ID if authorized as admin.
     *
     * @param id the ID of the venue to get
     * @return the venue detail DTO with the given ID
     * @throws ResponseStatusException with HTTP status 404 if venue is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<VenueDto> getVenueById(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/venue/{}", id);
        VenueDto venueDetailDto = venueService.getVenueById(id);
        return ResponseEntity.ok(venueDetailDto);
    }

    /**
     * Update a specific venue by ID if authorized as admin.
     *
     * @param id       the ID of the venue to update
     * @param venueDto the DTO containing the updated venue information
     * @return the updated venue DTO
     * @throws ResponseStatusException with HTTP status 400 if validation fails, 404 if venue is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<VenueDto> updateVenue(@PathVariable("id") Long id, @Valid @RequestBody VenueDto venueDto) {
        LOGGER.info("PUT /api/v1/venue/{}", id);
        VenueDto updatedVenueDto = venueService.updateVenue(venueDto);
        return ResponseEntity.ok(updatedVenueDto);
    }

    /**
     * Get all stages for a specific venue if authorized as admin.
     *
     * @param venueId the ID of the venue
     * @return list of stage DTOs belonging to the venue
     * @throws ResponseStatusException with HTTP status 404 if venue is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{venueId}/stages")
    public ResponseEntity<List<StageDto>> getStagesByVenueId(@PathVariable("venueId") Long venueId) {
        LOGGER.info("GET /api/v1/venue/{}/stages", venueId);
        List<StageDto> stages = stageService.getStagesByVenueId(venueId);
        return ResponseEntity.ok(stages);
    }
}
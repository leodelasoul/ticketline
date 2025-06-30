package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueAndStageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.IVenueService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StageService;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidationGroups;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<List<VenueDetailDto>> getAllVenues() {
        LOGGER.info("GET /api/v1/venue");
        List<VenueDetailDto> venues = venueService.getAllVenues();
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
    public ResponseEntity<VenueDetailDto> getVenueById(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/venue/{}", id);
        VenueDetailDto venueDetailDto = venueService.getVenueById(id);
        return ResponseEntity.ok(venueDetailDto);
    }

    /**
     * Update a specific venue by ID if authorized as admin.
     *
     * @param id             the ID of the venue to update
     * @param venueDetailDto the DTO containing the updated venue information
     * @return the updated venue DTO
     * @throws ResponseStatusException with HTTP status 400 if validation fails, 404 if venue is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<VenueDetailDto> updateVenue(@PathVariable("id") Long id, @Valid @RequestBody VenueDetailDto venueDetailDto) {
        LOGGER.info("PUT /api/v1/venue/{}", id);
        LOGGER.debug("request body: {}", venueDetailDto);
        VenueDetailDto updatedVenueDetailDto = venueService.updateVenue(venueDetailDto);
        return ResponseEntity.ok(updatedVenueDetailDto);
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
    public ResponseEntity<List<StageDetailDto>> getStagesByVenueId(@PathVariable("venueId") Long venueId) {
        LOGGER.info("GET /api/v1/venue/{}/stages", venueId);
        List<StageDetailDto> stages = stageService.getStagesByVenueId(venueId);
        return ResponseEntity.ok(stages);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<List<VenueDetailDto>> searchVenues(@RequestParam("searchTerm") String searchTerm) {
        LOGGER.info("GET /api/v1/venue/search");
        LOGGER.debug("Request Parameter: {}", searchTerm);
        List<VenueDetailDto> venues = venueService.searchVenues(searchTerm);
        return ResponseEntity.ok(venues);
    }

    /**
     * Creates a new venue with a stage.
     *
     * @param venueAndStageDto the venue and stage data to create
     * @return the created venue with stage
     * @throws ValidationException when values are invalid
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/with-stage")
    public ResponseEntity<VenueAndStageDto> createVenueWithStage(
        @Validated(ValidationGroups.Create.class) @RequestBody VenueAndStageDto venueAndStageDto)
        throws ValidationException {
        LOGGER.info("POST /api/v1/venue/with-stage");
        LOGGER.debug("Creating venue with stage: {}", venueAndStageDto);
        VenueAndStageDto createdVenueAndStageDto = venueService.createVenueWithStage(venueAndStageDto);
        return ResponseEntity.ok(createdVenueAndStageDto);
    }
}
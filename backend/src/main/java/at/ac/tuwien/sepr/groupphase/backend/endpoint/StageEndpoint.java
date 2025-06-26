package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.service.ISectorService;
import at.ac.tuwien.sepr.groupphase.backend.service.IStageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping("/api/v1/stage")
public class StageEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IStageService stageService;
    private final ISectorService sectorService;

    public StageEndpoint(IStageService stageService, ISectorService sectorService) {
        this.stageService = stageService;
        this.sectorService = sectorService;
    }

    /**
     * Get all stages if authorized as admin.
     *
     * @return list of all stage DTOs
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<StageDetailDto>> getAllStages() {
        LOGGER.info("GET /api/v1/stage");
        List<StageDetailDto> stages = stageService.getAllStages();
        return ResponseEntity.ok(stages);
    }

    /**
     * Get a specific stage by ID if authorized as admin.
     *
     * @param id the ID of the stage to get
     * @return the stage DTO with the given ID
     * @throws ResponseStatusException with HTTP status 404 if stage is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<StageDetailDto> getStageById(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/stage/{}", id);
        StageDetailDto stageDetailDto = stageService.getStageById(id);
        return ResponseEntity.ok(stageDetailDto);
    }

    /**
     * Get a specific stage by ID with all its sectors and seats if authorized as admin.
     *
     * @param id the ID of the stage to get
     * @return the stage DTO with all sectors and seats
     * @throws ResponseStatusException with HTTP status 404 if stage is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/with-sectors-and-seats")
    public ResponseEntity<StageWithSectorsAndSeatsDto> getStageWithSectorsAndSeats(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/stage/{}/with-sectors-and-seats", id);
        LOGGER.debug("Attempting to retrieve stage with ID {} including sectors and seats", id);
        StageWithSectorsAndSeatsDto stageWithSectorsAndSeats = stageService.getStageWithSectorsAndSeats(id);
        LOGGER.debug("Successfully retrieved stage with ID {}: {}", id, stageWithSectorsAndSeats);
        return ResponseEntity.ok(stageWithSectorsAndSeats);
    }

    /**
     * Get sectors by stage ID.
     *
     * @param id the stage ID to get its sectors from
     * @return the sectors dtos
     * @throws ResponseStatusException with HTTP status 404 if stage is not found
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/sectors")
    public ResponseEntity<List<SectorDto>> getSectorsOfStageId(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/stage/{}/sectors", id);
        LOGGER.debug("Attempting to retrieve sectors of stage with ID {}", id);
        List<SectorDto> sectors = sectorService.getSectorsOfStageId(id);
        LOGGER.debug("Successfully retrieved sectors of stage with ID {}: {}", id, sectors);
        return ResponseEntity.ok(sectors);
    }



    /**
     * Get the stage with all its sectors and seats including reservation status for a specific performance.
     *
     * @param performanceId the ID of the performance to check seat reservations for
     * @return the stage DTO with all sectors and seats including reservation status
     * @throws ResponseStatusException with HTTP status 404 if performance is not found
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/with-seats-status")
    public ResponseEntity<StageWithSectorsAndSeatsStatusDto> getStageWithSeatsStatusByPerformance(
        @RequestParam("performanceId") Long performanceId) {
        LOGGER.info("GET /api/v1/stage/with-seats-status?performanceId={}", performanceId);
        LOGGER.debug("Attempting to retrieve stage including sectors, seats and reservation status for performance {}",
            performanceId);
        StageWithSectorsAndSeatsStatusDto stageWithSeatsStatus = stageService.getStageWithSeatsStatusByPerformance(performanceId);
        LOGGER.debug("Successfully retrieved stage with seat status for performance {}", performanceId);
        return ResponseEntity.ok(stageWithSeatsStatus);
    }
}
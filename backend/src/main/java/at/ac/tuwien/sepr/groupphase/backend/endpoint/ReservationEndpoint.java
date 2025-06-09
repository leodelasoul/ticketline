package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IEventService;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/reservation")
public class ReservationEndpoint {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IReservationService reservationService;

    public ReservationEndpoint(IReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Retrieves a paginated list of reservation groups for the currently authenticated user.
     * This endpoint is accessible to users with roles {@code ADMIN} or {@code USER}.
     * The user's identity is determined from the security context.
     *
     * @param pageable pagination information, including page number and size (default page size is 10)
     * @return {@link ResponseEntity} containing a page of {@link ReservationGroupDto} objects associated with the user
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/getUsersReservationGroups")
    public ResponseEntity<Page<ReservationGroupDto>> getUsersReservationGroups(@PageableDefault(10) Pageable pageable) {
        LOG.info("GET /api/v1/reservation/getUsersReservationGroups");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Page<ReservationGroupDto> results = reservationService.getReservationGroupByUserId(auth.getName(), pageable);
        return ResponseEntity.ok(results);
    }

}

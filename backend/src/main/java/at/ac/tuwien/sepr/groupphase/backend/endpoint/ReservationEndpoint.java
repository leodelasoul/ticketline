package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatReservationRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithPerformanceAndStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservation")
public class ReservationEndpoint {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IReservationService reservationService;
    private final IUserService userService;

    public ReservationEndpoint(IReservationService reservationService, IUserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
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


    /**
     * main endpoint method for reservation and initial step for checkout functionality.
     *
     * @param reservedSeats sent seats
     * @param isCheckout    wether called as checkout method
     * @return amount of reserved/bought seats
     * @throws ValidationException throws custom handled validationexception
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostMapping("")
    public ResponseEntity<Integer> createReservation(@Valid @RequestBody
                                                     SeatReservationRequestDto reservedSeats, @RequestParam(name = "isCheckout") boolean isCheckout) throws ValidationException {
        String authUser = SecurityContextHolder.getContext().getAuthentication().getName();
        String callingUser = this.userService.getById(reservedSeats.getSeats().getFirst().getUserId()).getEmail();
        if (authUser.equals(callingUser)) {
            return ResponseEntity.status(HttpStatus.CREATED).body(this.reservationService.createReservation(reservedSeats.getSeats(), isCheckout));
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot reserve seats for different user");
    }


    /**
     * deletes a whole reservation or single seats.
     *
     * @param reservations a single seat or multiple
     * @return the amount of canceled seats
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @DeleteMapping("")
    public ResponseEntity<Integer> delete(@RequestBody @Valid ReservationGroupDto reservations) {
        String authUser = SecurityContextHolder.getContext().getAuthentication().getName();
        String callingUser = this.userService.getById(reservations.getUserId()).getEmail();
        if (authUser.equals(callingUser)) {
            return ResponseEntity.status(HttpStatus.OK).body(this.reservationService.delete(reservations));
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation doesnt belong to user");
    }


}

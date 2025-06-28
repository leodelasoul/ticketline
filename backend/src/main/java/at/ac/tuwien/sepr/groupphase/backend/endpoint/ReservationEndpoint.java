package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatReservationRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.service.ICallerVerificationService;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/reservation")
public class ReservationEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IReservationService reservationService;
    private final ICallerVerificationService callerVerificationService;

    public ReservationEndpoint(IReservationService reservationService, ICallerVerificationService callerVerificationService) {
        this.reservationService = reservationService;
        this.callerVerificationService = callerVerificationService;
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
        LOGGER.info("GET /api/v1/reservation/getUsersReservationGroups");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Page<ReservationGroupDto> results = reservationService.getReservationGroupByUserId(auth.getName(), pageable);
        return ResponseEntity.ok(results);
    }


    /**
     * main endpoint method for reservation and initial step for checkout functionality.
     *
     * @param reservedSeats sent seats
     * @return reservationNumber
     * @throws ValidationException throws custom handled validationexception
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostMapping("")
    public ResponseEntity<Long> createReservation(@Valid @RequestBody SeatReservationRequestDto reservedSeats,
                                                  @RequestParam(name = "isCheckout") boolean isCheckout) throws ValidationException {
        LOGGER.info("POST /api/v1/reservation");
        String authUser = SecurityContextHolder.getContext().getAuthentication().getName();
        if (callerVerificationService.verifyCallerWithUser(authUser, reservedSeats.getSeats().getFirst().getUserId())) {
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
        LOGGER.info("DELETE /api/v1/reservation");
        LOGGER.info("Request Body: {}", reservations);
        String authUser = SecurityContextHolder.getContext().getAuthentication().getName();
        if (callerVerificationService.verifyCallerWithUser(authUser, reservations.getUserId())) {
            return ResponseEntity.status(HttpStatus.OK).body(this.reservationService.delete(reservations));
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reservation doesnt belong to user");
    }


}

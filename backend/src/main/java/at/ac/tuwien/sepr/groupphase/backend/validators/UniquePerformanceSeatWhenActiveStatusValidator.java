package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatReservationRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithPerformanceAndStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Validator for checking if given Reservation has unique Performance and Seat, when reservation status is not cancelled.
 */
@Component
public class UniquePerformanceSeatWhenActiveStatusValidator implements ConstraintValidator<UniquePerformanceSeatWhenActiveStatus, SeatReservationRequestDto> {

    @Autowired
    private ReservationRepository reservationRepository;
    private PerformanceRepository performanceRepository;

    @Override
    public boolean isValid(SeatReservationRequestDto request, ConstraintValidatorContext context) {
        if (request == null || request.getSeats() == null || request.getSeats().isEmpty()) {
            return true;
        }

        if (reservationRepository == null) {
            return true;
        }


        boolean hasViolation = false;

        for (int i = 0; i < request.getSeats().size(); i++) {
            SeatWithPerformanceAndStatusDto seat = request.getSeats().get(i);

            if (seat == null || seat.getId() == null || seat.getPerformanceId() == null) {
                continue;
            }

            List<Reservation> reservations = reservationRepository.findReservationsByPerformanceIdAndSeatId(seat.getPerformanceId(), seat.getId());

            if (!reservations.isEmpty()) {
                for (Reservation r : reservations) {
                    if (r.getStatus() == ReservationStatus.PICKUP || r.getStatus() == ReservationStatus.BOUGHT) {
                        hasViolation = true;
                        break;
                    }
                }
            }
        }

        return !hasViolation;
    }
}
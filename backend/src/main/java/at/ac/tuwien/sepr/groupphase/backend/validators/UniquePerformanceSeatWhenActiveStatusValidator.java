package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Validator for checking if given Reservation has unique Performance and Seat, when reservation status is not cancelled.
 */
@Component
public class UniquePerformanceSeatWhenActiveStatusValidator implements ConstraintValidator<UniquePerformanceSeatWhenActiveStatus, ReservationMinimalDto> {
    @Autowired
    private ReservationRepository reservationRepository;

    @Override
    public boolean isValid(ReservationMinimalDto reservation, ConstraintValidatorContext context) {
        if (reservation == null) {
            return true;
        }
        if (reservationRepository == null) {
            return true;
        }
        List<Reservation> reservations = reservationRepository.findReservationsByPerformanceIdAndSeatId(reservation.getPerformanceId(), reservation.getSeatId());
        if (reservations.isEmpty()) {
            return true;
        }
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.PICKUP || r.getStatus() == ReservationStatus.BOUGHT) {
                return r.getId().equals(reservation.getId());
            }
        }
        return true;
    }
}

package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UniquePerformanceSeatWhenActiveStatusValidator implements ConstraintValidator<UniquePerformanceSeatWhenActiveStatus, Reservation> {
    @Autowired
    private ReservationRepository reservationRepository;

    @Override
    public boolean isValid(Reservation reservation, ConstraintValidatorContext context) {
        if (reservation == null) {
            return true;
        }
        if (reservationRepository == null) {
            return true;
        }
        List<Reservation> reservations = reservationRepository.findReservationsByPerformanceAndSeat(reservation.getPerformance(), reservation.getSeat());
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

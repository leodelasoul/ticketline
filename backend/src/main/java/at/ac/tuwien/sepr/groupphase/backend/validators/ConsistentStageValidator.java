package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentStage;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validator for checking if given Reservation has consistent Stage.
 */
@Component
public class ConsistentStageValidator implements ConstraintValidator<ConsistentStage, ReservationMinimalDto> {
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private PerformanceRepository performanceRepository;

    @Override
    public boolean isValid(ReservationMinimalDto reservation, ConstraintValidatorContext constraintValidatorContext) {
        if (reservation == null || performanceRepository == null || seatRepository == null) {
            return true;
        }
        Seat seat = seatRepository.findSeatById(reservation.getSeatId());
        Performance performance = performanceRepository.findPerformanceById(reservation.getPerformanceId());
        if (seat == null || performance == null) {
            return true;
        }
        return seat.getStage().equals(performance.getStage());
    }
}

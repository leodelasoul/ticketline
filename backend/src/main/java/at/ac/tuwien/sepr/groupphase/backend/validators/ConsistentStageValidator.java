package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentStage;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.LazyInitializationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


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
        Stage seatStage = seatRepository.findSeatById(reservation.getSeatId()).getStage();
        Stage performanceStage = performanceRepository.findPerformanceById(reservation.getPerformanceId()).getStage();
        return seatStage.equals(performanceStage);
    }
}

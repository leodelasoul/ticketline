package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentVenue;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given Performance has consistent Venue.
 */
public class ConsistenVenueValidator implements ConstraintValidator<ConsistentVenue, PerformanceMinimalDto> {
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private StageRepository stageRepository;

    @Override
    public boolean isValid(PerformanceMinimalDto performanceDto, ConstraintValidatorContext context) {
        if (performanceDto == null || eventRepository == null || stageRepository == null) {
            return true;
        }
        Event event = eventRepository.findEventById(performanceDto.getEventId());
        Stage stage = stageRepository.findStageById(performanceDto.getStageId());
        if (event == null || stage == null) {
            return true;
        }
        return event.getVenue().equals(stage.getVenue());
    }
}

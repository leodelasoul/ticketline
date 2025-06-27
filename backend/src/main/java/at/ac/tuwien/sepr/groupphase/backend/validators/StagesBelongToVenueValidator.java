package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.StagesBelongToVenue;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;


public class StagesBelongToVenueValidator implements ConstraintValidator<StagesBelongToVenue, EventCreateDto> {


    @Override
    public boolean isValid(EventCreateDto eventCreateDto, ConstraintValidatorContext context) {
        if (eventCreateDto == null || eventCreateDto.getVenue() == null || eventCreateDto.getPerformances() == null) {
            return true;
        }

        Long venueId = eventCreateDto.getVenue().getId();

        for (PerformanceCreateDto performanceCreateDto : eventCreateDto.getPerformances()) {
            if (! venueId.equals(performanceCreateDto.getStage().getVenueId())) {
                return false;
            }
        }

        return true;
    }
}

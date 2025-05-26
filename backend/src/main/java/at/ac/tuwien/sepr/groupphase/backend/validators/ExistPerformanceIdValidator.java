package at.ac.tuwien.sepr.groupphase.backend.validators;


import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given PerformanceId exists in Performance Table in Database.
 */
public class ExistPerformanceIdValidator implements ConstraintValidator<ExistPerformanceId, Long> {

    @Autowired
    private PerformanceRepository performanceRepository;

    @Override
    public boolean isValid(Long performanceId, ConstraintValidatorContext constraintValidatorContext) {
        if (performanceId == null || performanceRepository == null) {
            return true;
        }
        return performanceRepository.existsById(performanceId);
    }
}

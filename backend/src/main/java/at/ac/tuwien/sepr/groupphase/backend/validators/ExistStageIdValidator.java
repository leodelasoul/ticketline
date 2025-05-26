package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistStageId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given StageId exists in Stage Table in Database.
 */
public class ExistStageIdValidator implements ConstraintValidator<ExistStageId, Long> {

    @Autowired
    private StageRepository stageRepository;

    @Override
    public boolean isValid(Long stageId, ConstraintValidatorContext constraintValidatorContext) {
        if (stageId == null || stageRepository == null) {
            return true;
        }
        return stageRepository.existsById(stageId);
    }
}

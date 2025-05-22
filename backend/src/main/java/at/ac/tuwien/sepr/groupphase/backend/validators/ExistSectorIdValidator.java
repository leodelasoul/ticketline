package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSectorId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given SectorId exists in Sector Table in Database.
 */
public class ExistSectorIdValidator implements ConstraintValidator<ExistSectorId, Long> {

    @Autowired
    private SectorRepository sectorRepository;

    @Override
    public boolean isValid(Long sectorId, ConstraintValidatorContext constraintValidatorContext) {
        if (sectorId == null || sectorRepository == null) {
            return true;
        }
        return sectorRepository.existsById(sectorId);
    }
}

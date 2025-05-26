package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistArtistId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given ArtistId exists in Artist Table in Database.
 */
public class ExistArtistIdValidator implements ConstraintValidator<ExistArtistId, Long> {

    @Autowired
    private ArtistRepository artistRepository;

    @Override
    public boolean isValid(Long artistId, ConstraintValidatorContext constraintValidatorContext) {
        if (artistId == null || artistRepository == null) {
            return true;
        }
        return artistRepository.existsById(artistId);
    }
}

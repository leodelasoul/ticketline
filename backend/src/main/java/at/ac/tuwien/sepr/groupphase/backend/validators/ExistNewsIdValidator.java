package at.ac.tuwien.sepr.groupphase.backend.validators;

import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistNewsId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Validator for checking if given NewsId exists in News Table in Database.
 */
public class ExistNewsIdValidator implements ConstraintValidator<ExistNewsId, Long> {

    @Autowired
    private NewsRepository newsRepository;

    @Override
    public boolean isValid(Long newsId, ConstraintValidatorContext constraintValidatorContext) {
        if (newsId == null || newsRepository == null) {
            return true;
        }
        return newsRepository.existsById(newsId);
    }
}


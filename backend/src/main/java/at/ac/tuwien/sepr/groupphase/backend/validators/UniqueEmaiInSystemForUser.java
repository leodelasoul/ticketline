package at.ac.tuwien.sepr.groupphase.backend.validators;


import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueEmail;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;

public class UniqueEmaiInSystemForUser implements ConstraintValidator<UniqueEmail, Object> {

    @Autowired
    private UserRepository userRepository;

    private String idField;

    @Override
    public void initialize(UniqueEmail constraintAnnotation) {
        this.idField = constraintAnnotation.idField();
    }

    @Override
    public boolean isValid(Object target, ConstraintValidatorContext context) {
        try {
            BeanWrapper wrapper = PropertyAccessorFactory.forBeanPropertyAccess(target);
            String email = (String) wrapper.getPropertyValue("email");
            if (email == null) {
                return true;
            }
            Long id = null;

            if (! idField.isEmpty()) {
                id = (Long) wrapper.getPropertyValue(idField);
            }

            boolean emailExists = (id == null)
                ? userRepository.existsByEmail(email)
                : userRepository.existsByEmailAndIdNot(email, id);
            return ! emailExists;
        } catch (Exception e) {
            return false;
        }
    }
}


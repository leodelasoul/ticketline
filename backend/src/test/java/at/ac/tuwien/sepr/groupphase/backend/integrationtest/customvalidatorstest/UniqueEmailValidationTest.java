package at.ac.tuwien.sepr.groupphase.backend.integrationtest.customvalidatorstest;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Order(14)
public class UniqueEmailValidationTest extends BaseIntegrationTest {

    @Autowired
    Validator validator;

    @Test
    void validateWithUniqueEmail() {
        UserUpdateDto updateUser = new UserUpdateDto();
        updateUser.setEmail("unique@unique.at");
        updateUser.setId(2L);
        Set<ConstraintViolation<UserUpdateDto>> violations = validator.validate(updateUser);
        assertThat(violations).hasSize(0);
    }
    @Test
    void validateWithDuplicatedEmail() {
        UserUpdateDto updateUser = new UserUpdateDto();
        updateUser.setId(2L);
        updateUser.setEmail("AdminLastname0@test.com");
        Set<ConstraintViolation<UserUpdateDto>> violations = validator.validate(updateUser);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("This email address already exists");
    }
}

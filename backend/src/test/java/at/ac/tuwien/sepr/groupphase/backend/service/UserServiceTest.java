package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OnlyAdminException;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SeenNewsService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles({"test", "generateData"})
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;


    @Test
    void deleteNonExistentUserThrowsNotFoundException() {
        assertThrows(NotFoundException.class, () -> userService.deleteUser(-1L));
    }

    @Test
    void deleteExistingUser() {
        UserCreateDto user = new UserCreateDto();
        user.setEmail("testmail@email.com");
        user.setPassword("password");
        user.setFirstName("firstName");
        user.setLastName("lastName");
        user.setDateOfBirth(LocalDate.of(2000, 1, 1));
        user.setAdmin(false);
        user.setBlocked(false);
        UserDetailDto details = userService.createUser(user);
        userService.deleteUser(details.getId());
        assertThrows(NotFoundException.class, () -> userService.getById(details.getId()));
    }

    @Test
    @Disabled
    void deleteLastAdminUserThrowsOnlyAdminException() {
        UserCreateDto user = new UserCreateDto();
        user.setEmail("testmail@email.com");
        user.setPassword("password");
        user.setFirstName("firstName");
        user.setLastName("lastName");
        user.setDateOfBirth(LocalDate.of(2000, 1, 1));
        user.setAdmin(true);
        user.setBlocked(false);
        UserDetailDto details = userService.createUser(user);
        assertThrows(OnlyAdminException.class, () -> userService.deleteUser(details.getId()));
    }
}

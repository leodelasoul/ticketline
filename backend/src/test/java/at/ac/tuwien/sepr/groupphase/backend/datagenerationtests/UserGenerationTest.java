package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class UserGenerationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void getAllGeneratedUsers() {
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(1000);
    }

    @Test
    void getFirstGeneratedUser() {
        User user = userRepository.findUserById(1L);
        assertThat(user.getEmail()).isEqualTo("admin.one@test.com");
        assertThat(user.getFirstName()).isEqualTo("Admin");
        assertThat(user.getLastName()).isEqualTo("One");
    }
}

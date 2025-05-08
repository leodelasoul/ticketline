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
    void getFirstGeneratedAdmin() {
        User user = userRepository.findUserById(1L);
        assertThat(user.getEmail()).isEqualTo("Admin0Lastname0@test.com");
        assertThat(user.getFirstName()).isEqualTo("Admin 0");
        assertThat(user.getLastName()).isEqualTo("Lastname 0");
        assertThat(user.isAdmin()).isTrue();
        assertThat(user.isBlocked()).isFalse();
        assertThat(user.getPassword()).doesNotContain("Password");
    }

    @Test
    void getFirstGeneratedUser() {
        User user = userRepository.findUserById(31L);
        assertThat(user.getEmail()).isEqualTo("User0Lastname0@test.com");
        assertThat(user.getFirstName()).isEqualTo("User 0");
        assertThat(user.getLastName()).isEqualTo("Lastname 0");
        assertThat(user.isAdmin()).isFalse();
        assertThat(user.isBlocked()).isFalse();
        assertThat(user.getPassword()).doesNotContain("Password");
    }
}

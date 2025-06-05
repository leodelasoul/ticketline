package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
@Disabled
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
        assertThat(user.getEmail()).isEqualTo("AdminLastname0@test.com");
        assertThat(user.getFirstName()).isEqualTo("Admin");
        assertThat(user.getLastName()).isEqualTo("Lastname 0");
        assertThat(user.getAdmin()).isTrue();
        assertThat(user.getBlocked()).isFalse();
        assertThat(user.getPassword()).doesNotContain("Password");
    }

    @Test
    void getFirstGeneratedUser() {
        User user = userRepository.findUserById(31L);
        assertThat(user.getEmail()).isEqualTo("UserLastname0@test.com");
        assertThat(user.getFirstName()).isEqualTo("User");
        assertThat(user.getLastName()).isEqualTo("Lastname 0");
        assertThat(user.getAdmin()).isFalse();
        assertThat(user.getBlocked()).isFalse();
        assertThat(user.getPassword()).doesNotContain("Password");
    }
}

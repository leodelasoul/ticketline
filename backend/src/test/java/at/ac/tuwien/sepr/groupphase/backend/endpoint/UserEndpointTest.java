package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
@Transactional
class UserEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        User newUser = User.builder()
            .email("testmail@gmail.com")
            .password("password")
            .blocked(false)
            .firstName("Test")
            .lastName("User")
            .dateOfBirth(LocalDate.of(2001, 1, 1))
            .admin(false)
            .build();
        userRepository.save(newUser);
    }

    @Test
    @WithMockUser(roles = {"USER"}, username = "testmail@gmail.com")
    void userDeleteTheirAccount_returns200() throws Exception {
        long id = userRepository.findUserByEmail("testmail@gmail.com").getId();
        mockMvc.perform(delete("/api/v1/user/delete/" + id)).andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"USER"}, username = "testmail@gmail.com")
    void userDeleteNotTheirAccount_returns403() throws Exception {
        mockMvc.perform(delete("/api/v1/user/delete/-1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void adminDeleteAnotherUser_returns200() throws Exception {
        long id = userRepository.findUserByEmail("testmail@gmail.com").getId();
        mockMvc.perform(delete("/api/v1/user/delete/" + id)).andExpect(status().isNoContent());
    }
}

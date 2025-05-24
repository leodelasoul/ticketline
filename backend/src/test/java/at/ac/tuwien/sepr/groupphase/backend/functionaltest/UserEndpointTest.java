package at.ac.tuwien.sepr.groupphase.backend.functionaltest;

import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class UserEndpointTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private UserRepository userRepository;

  @Test
  @WithMockUser(roles = {"USER"}, username = "testmail@gmail.com")
  void userDeleteTheirAccount_returns200() throws Exception {
    userRepository.deleteByEmail("testmail@gmail.com");
    User newUser = User.UserBuilder.anUser()
        .withEmail("testmail@gmail.com")
        .withPassword("password")
        .withBlocked(false)
        .withFirstName("Test")
        .withLastName("User")
        .withDateOfBirth(LocalDate.of(2001,1,1))
        .withAdmin(false)
        .build();
    userRepository.save(newUser);
    mockMvc.perform(delete("/api/v1/user/delete/testmail@gmail.com")).andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = "testmail@gmail.com")
  void userDeleteNotTheirAccount_returns403() throws Exception {
    mockMvc.perform(delete("/api/v1/user/delete/testmail1@gmail.com")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = {"ADMIN"})
  void adminDeleteAnotherUser_returns200() throws Exception {
    userRepository.deleteByEmail("testmail@gmail.com");
    User newUser = User.UserBuilder.anUser()
        .withEmail("testmail@gmail.com")
        .withPassword("password")
        .withBlocked(false)
        .withFirstName("Test")
        .withLastName("User")
        .withDateOfBirth(LocalDate.of(2001,1,1))
        .withAdmin(false)
        .build();
    userRepository.save(newUser);
    mockMvc.perform(delete("/api/v1/user/delete/testmail@gmail.com")).andExpect(status().isNoContent());
  }
}

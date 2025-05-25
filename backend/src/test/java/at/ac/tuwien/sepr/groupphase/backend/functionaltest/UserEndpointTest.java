package at.ac.tuwien.sepr.groupphase.backend.functionaltest;

import at.ac.tuwien.sepr.groupphase.backend.config.SecurityConfig;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
class UserEndpointTest {

    String BASE_URL = "/api/v1/user/";
    UserCreateDto userCreateDto = new UserCreateDto();
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    @Tag("needsSetup")
    void setUp() {
        userCreateDto.setPassword("testi123");
        userCreateDto.setFirstName("John");
        userCreateDto.setLastName("Doe");
        userCreateDto.setDateOfBirth(LocalDate.of(2001, 1, 1));
        userCreateDto.setAdmin(false);
        userCreateDto.setBlocked(false);
        userCreateDto.setEmail(UUID.randomUUID() + "@test.com");
    }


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
            .withDateOfBirth(LocalDate.of(2001, 1, 1))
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
            .withDateOfBirth(LocalDate.of(2001, 1, 1))
            .withAdmin(false)
            .build();
        userRepository.save(newUser);
        mockMvc.perform(delete("/api/v1/user/delete/testmail@gmail.com")).andExpect(status().isNoContent());
    }


    @Test
    @Tag("needsSetup")
    @Transactional
    public void registerUserAndCreateVerificationCode() throws Exception {
        mockMvc.perform(post(BASE_URL + "verificationCode")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(this.userCreateDto)))
            .andExpect(status().isCreated());
    }


    @Test
    @Tag("needsSetup")
    @Transactional
    public void verifyVerificationCodeAndUserCreate() throws Exception {
        String verificationCode = userService.createVerificationCode(userCreateDto).getVerificationCode();
        mockMvc.perform(get(BASE_URL + "verificationCode").param("code", verificationCode)).andExpect(status().isFound());
    }

    @Test
    public void verifyVerificationCodeAndUserCreateInvalid() throws Exception {
        mockMvc.perform(get(BASE_URL + "verificationCode").param("code", "invalid")).andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    public void getByIdValid() throws Exception {
        mockMvc.perform(get(BASE_URL + 1)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email", is("AdminLastname0@test.com")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void getBlockedStatusValid() throws Exception {
        mockMvc.perform(get(BASE_URL + "blocked")
                .param("email", "AdminLastname0@test.com"))
            .andExpect(status().isOk())
            .andExpect(content().string("false"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    @Tag("needsSetup")
    public void createUserValid() throws Exception {
        mockMvc.perform(post("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(this.userCreateDto)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void getAllUsersValid() throws Exception {
        mockMvc.perform(get("/api/v1/user")
                .param("page", "0")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void searchForUserValid() throws Exception {
        mockMvc.perform(get(BASE_URL + "search")
                .param("page", "0")
                .param("fullName", "Admin Lastname 0")
                .param("email", "a")
                .param("admin", "YES")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].email", is("AdminLastname0@test.com")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void setUserBlocked() throws Exception {
        mockMvc.perform(put(BASE_URL + "block/" + 2))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void setUserUnblocked() throws Exception {
        mockMvc.perform(put(BASE_URL + "unblock/" + 2))
            .andExpect(status().isNoContent());
    }
}

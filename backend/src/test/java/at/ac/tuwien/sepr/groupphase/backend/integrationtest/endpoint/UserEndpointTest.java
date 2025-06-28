package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.UserDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Order(3)
@Transactional
public class UserEndpointTest extends BaseIntegrationTest {

    String BASE_URL = "/api/v1/user/";
    UserCreateDto userCreateDto = new UserCreateDto();
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private IEmailService emailService;

    @Autowired
    private UserDataGenerator userDataGenerator;

    @BeforeAll
    void initTestData() {
        userDataGenerator.generateData();
    }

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

    @BeforeEach
    @Tag("needsSetupDb")
    void setUpDb() {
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
    @Tag("needsSetupDb")
    void userDeleteTheirAccount_returns200() throws Exception {
        long id = userRepository.findUserByEmail("testmail@gmail.com").getId();
        mockMvc.perform(delete("/api/v1/user/" + id)).andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = {"USER"}, username = "testmail@gmail.com")
    @Tag("needsSetupDb")
    void userDeleteNotTheirAccount_returns403() throws Exception {
        mockMvc.perform(delete("/api/v1/user/-1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    @Tag("needsSetupDb")
    void adminDeleteAnotherUser_returns200() throws Exception {
        long id = userRepository.findUserByEmail("testmail@gmail.com").getId();
        mockMvc.perform(delete("/api/v1/user/" + id)).andExpect(status().isNoContent());
    }


    @Test
    @Tag("needsSetup")
    void registerUserAndCreateVerificationCode() throws Exception {
        mockMvc.perform(post(BASE_URL + "verificationCode")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(this.userCreateDto)))
            .andExpect(status().isCreated());
    }


    @Test
    @Tag("needsSetup")
    void verifyVerificationCodeAndUserCreate() throws Exception {
        String verificationCode = userService.createVerificationCode(userCreateDto).getVerificationCode();
        mockMvc.perform(get(BASE_URL + "verificationCode").param("code", verificationCode)).andExpect(status().isFound());
    }

    @Test
    void verifyVerificationCodeAndUserCreateInvalid() throws Exception {
        mockMvc.perform(get(BASE_URL + "verificationCode").param("code", "invalid")).andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void getByIdValid() throws Exception {
        long id = userRepository.findUserByEmail("AdminLastname0@test.com").getId();
        mockMvc.perform(get(BASE_URL + id)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email", is("AdminLastname0@test.com")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getBlockedStatusValid() throws Exception {
        mockMvc.perform(get(BASE_URL + "blocked")
                .param("email", "AdminLastname0@test.com"))
            .andExpect(status().isOk())
            .andExpect(content().string("false"));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test@test.at")
    void getOtherUserDetailsByIDReturnsForbidden() throws Exception {
        mockMvc.perform(get(BASE_URL + "1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test@test.at")
    @Tag("needsSetupDb")
    void getOtherUserDetailsByEmailReturnsForbidden() throws Exception {
        mockMvc.perform(get(BASE_URL + "find").param("email", "testmail@gmail.com")).andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    @Tag("needsSetup")
    void createUserValid() throws Exception {
        mockMvc.perform(post("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(this.userCreateDto)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllUsersValid() throws Exception {
        mockMvc.perform(get("/api/v1/user")
                .param("page", "0")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(greaterThan(0))));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void searchForUserValid() throws Exception {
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
    void setUserBlocked() throws Exception {
        long id = userRepository.findUserByEmail("AdminLastname0@test.com").getId();
        mockMvc.perform(put(BASE_URL + "block/" + id))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void setUserUnblocked() throws Exception {
        mockMvc.perform(put(BASE_URL + "unblock/" + 2))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserInValid() throws Exception {
        UserUpdateDto userUpdateDto = new UserUpdateDto();
        userUpdateDto.setId(1L);
        userUpdateDto.setEmail("AdminLastname1@test.com");
        mockMvc.perform(put(BASE_URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(userUpdateDto)))
            .andExpect(status().isBadRequest());

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserValid() throws Exception {
        UserUpdateDto userUpdateDto = new UserUpdateDto();
        userUpdateDto.setId(1L);
        userUpdateDto.setEmail("AdminLastnamexyz@test.com");
        userUpdateDto.setFirstName("Leonardo");
        userUpdateDto.setLastName("Di Caprio");
        userUpdateDto.setDateOfBirth(LocalDate.of(1993, 11, 3));
        mockMvc.perform(put(BASE_URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(userUpdateDto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email", is("AdminLastnamexyz@test.com")))
            .andExpect(jsonPath("$.firstName", is("Leonardo")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateUserInvalidBecauseNotAllowed() throws Exception {
        UserUpdateDto userUpdateDto = new UserUpdateDto();
        userUpdateDto.setId(2L);
        userUpdateDto.setEmail("AdminLastnamexyz@test.com");
        mockMvc.perform(put(BASE_URL + "/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(userUpdateDto)))
            .andExpect(status().isForbidden());
    }
}

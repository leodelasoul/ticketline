package at.ac.tuwien.sepr.groupphase.backend.functionaltest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.LoginEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "generateData"})
public class LoginEndpointTest {


    @Autowired
    private LoginEndpoint loginEndpoint;

    @Autowired
    private MockMvc mockMvc;


    @Test
    public void testUserAuthentication() throws Exception {
        UserLoginDto userLoginDto = new UserLoginDto();
        userLoginDto.setEmail("AdminLastname0@test.com");
        userLoginDto.setPassword("Password1");

        mockMvc.perform(post("/api/v1/authentication")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userLoginDto)))
            .andExpect(status().isOk());
    }

    @Test
    public void testAuthenticationWithInvalidCredentials() throws Exception {
        UserLoginDto userLoginDto = new UserLoginDto();
        userLoginDto.setEmail("AdminLastname0@test.com");
        userLoginDto.setPassword("WrongPassword");

        mockMvc.perform(post("/api/v1/authentication")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userLoginDto)))
            .andExpect(status().isUnauthorized());
    }
}


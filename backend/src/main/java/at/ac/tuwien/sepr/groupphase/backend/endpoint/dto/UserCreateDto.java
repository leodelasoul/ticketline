package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_PASSWORD_LENGTH;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;


public class UserCreateDto {

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should be valid")
    @Size(max = MAX_EMAIL_LENGTH, message = "Email cannot exceed " + MAX_EMAIL_LENGTH + " characters")
    private String email;


    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, max = MAX_PASSWORD_LENGTH, message = "Password must be at least 8 characters long and less than "
        + MAX_PASSWORD_LENGTH + " characters")
    private String password;

    @NotNull(message = "Admin status must be specified")
    private Boolean admin;

    @NotBlank(message = "First name cannot be blank")
    @Size(max = MAX_NAME_LENGTH, message = "First name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String firstName;

    @NotBlank(message = "Last name cannot be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Last name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String lastName;

    @NotNull(message = "Date of birth cannot be null")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Blocked status must be specified")
    private Boolean blocked;


    public UserCreateDto() {
    }

    public static UserCreateDto fromString(String jsonString) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        try {
            return mapper.readValue(jsonString, UserCreateDto.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize UserCreateDto", e);
        }
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public boolean isAdmin() {
        return admin;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isBlocked() {
        return blocked;
    }

    @Override
    public String toString() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

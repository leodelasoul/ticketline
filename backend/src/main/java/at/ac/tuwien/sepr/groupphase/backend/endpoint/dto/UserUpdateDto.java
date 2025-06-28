package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueEmail;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_PASSWORD_LENGTH;

@Getter
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@UniqueEmail(idField = "id")
public class UserUpdateDto {

    @Size(max = MAX_NAME_LENGTH, message = "First name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String firstName;
    @Size(max = MAX_NAME_LENGTH, message = "Last name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String lastName;
    @Email(message = "Email should be valid")
    @Size(max = MAX_EMAIL_LENGTH, message = "Email cannot exceed " + MAX_EMAIL_LENGTH + " characters")
    private String email;
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    private Boolean blocked;
    private Boolean admin;
    @NotNull(message = "user has to have a id")
    private Long id;
    @Size(min = 8, max = MAX_PASSWORD_LENGTH, message = "Password must be at least 8 characters long and less than "
        + MAX_PASSWORD_LENGTH + " characters")
    private String password;

}


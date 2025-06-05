package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.UserStatusSearchParameter;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserSearchDto {

    @Size(max = MAX_NAME_LENGTH * 2, message = "Full name search can't exceed " + MAX_NAME_LENGTH * 2 + " characters")
    String fullName;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateOfBirthAfter;
    @Size(max = MAX_EMAIL_LENGTH, message = "Email search can't exceed " + MAX_EMAIL_LENGTH + " characters")
    String email;
    UserStatusSearchParameter admin;
    UserStatusSearchParameter blocked;
}

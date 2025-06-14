package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ADDRESS_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutDto {

    @Size(max = MAX_NAME_LENGTH, message = "First name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String firstName;

    @Size(max = MAX_NAME_LENGTH, message = "Last name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String lastName;

    @Email(message = "Email should be valid")
    @Size(max = MAX_EMAIL_LENGTH, message = "Email cannot exceed " + MAX_EMAIL_LENGTH + " characters")
    private String email;

    @NotBlank(message = "Country cannot be empty")
    private String country;

    @NotBlank(message = "City cannot be empty")
    private String city;

    @NotBlank(message = "Postal Code cannot be empty")
    private String postalCode;

    @NotBlank(message = "Phone number cannot be empty")
    @Pattern(regexp = "\\d{7,20}", message = "Invalid phone number format")
    private Long phoneNumber;

    @NotNull(message = "The reservationGroupDto cannot be null")
    private ReservationGroupDto reservationGroup;

    @NotNull(message = "Address cannot be null")
    @Size(max = MAX_ADDRESS_LENGTH, message = "Address cannot exceed " + MAX_ADDRESS_LENGTH + " characters")
    private String address;


}

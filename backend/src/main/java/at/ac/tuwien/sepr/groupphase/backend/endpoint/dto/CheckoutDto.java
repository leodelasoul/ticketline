package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSeatId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ADDRESS_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_CITY_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_COUNTRY_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EMAIL_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_PHONE_NUMBER_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ZIP_CODE_LENGTH;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutDto {

    @NotBlank(message = "First Name cannot be empty")
    @Size(max = MAX_NAME_LENGTH, message = "First name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String firstName;

    @NotBlank(message = "Last Name cannot be empty")
    @Size(max = MAX_NAME_LENGTH, message = "Last name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String lastName;

    @NotBlank(message = "Email address cannot be empty")
    @Email(message = "Email should be valid")
    @Size(max = MAX_EMAIL_LENGTH, message = "Email cannot exceed " + MAX_EMAIL_LENGTH + " characters")
    private String email;

    @NotBlank(message = "Country cannot be empty")
    @Size(max = MAX_COUNTRY_LENGTH, message = "Country cannot be longer than " + MAX_COUNTRY_LENGTH)
    private String country;

    @NotBlank(message = "City cannot be empty")
    @Size(max = MAX_CITY_LENGTH, message = "City cannot be longer than " + MAX_CITY_LENGTH)
    private String city;

    @NotBlank(message = "Postal Code cannot be empty")
    @Size(max = MAX_ZIP_CODE_LENGTH, message = "Postal Code cannot be longer than " + MAX_ZIP_CODE_LENGTH)
    private String postalCode;

    @Size(max = MAX_PHONE_NUMBER_LENGTH, message = "Phone number can only have " + MAX_PHONE_NUMBER_LENGTH + " digits")
    @NotBlank(message = "Phone number cannot be empty")
    @Pattern(regexp = "^(\\+\\d{1,15}|0\\d{6,19})$", message = "Invalid phone number format. Phone Number has to start with '+' or '0'")
    private String phoneNumber;

    @NotNull(message = "Address cannot be null")
    @Size(max = MAX_ADDRESS_LENGTH, message = "Address cannot exceed " + MAX_ADDRESS_LENGTH + " characters")
    private String address;

    @ExistSeatId
    private Long singleSeatId;
    @Valid
    private ReservationInfoDto reservationInfo;

}

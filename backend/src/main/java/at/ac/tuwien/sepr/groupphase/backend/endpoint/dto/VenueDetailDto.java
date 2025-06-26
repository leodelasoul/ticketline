package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ADDRESS_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ZIP_CODE_LENGTH;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistVenueId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ADDRESS_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ZIP_CODE_LENGTH;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode
public class VenueDetailDto {

    @NotNull(message = "Venue ID must not be null")
    @ExistVenueId
    private Long id;

    @NotBlank(message = "Name must not be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Name must not be longer than " + MAX_NAME_LENGTH + " characters")
    private String name;

    @NotBlank(message = "Street must not be blank")
    @Size(max = MAX_ADDRESS_LENGTH, message = "Street must not be longer than " + MAX_ADDRESS_LENGTH + " characters")
    private String street;

    @NotBlank(message = "City must not be blank")
    @Size(max = MAX_ADDRESS_LENGTH, message = "City must not be longer than " + MAX_ADDRESS_LENGTH + " characters")
    private String city;

    @NotBlank(message = "Country must not be blank")
    @Size(max = MAX_ADDRESS_LENGTH, message = "Country must not be longer than " + MAX_ADDRESS_LENGTH + " characters")
    private String country;

    @NotBlank(message = "Zip code must not be blank")
    @Size(max = MAX_ZIP_CODE_LENGTH, message = "Zip code must not be longer than " + MAX_ZIP_CODE_LENGTH + " characters")
    private String zipCode;
}
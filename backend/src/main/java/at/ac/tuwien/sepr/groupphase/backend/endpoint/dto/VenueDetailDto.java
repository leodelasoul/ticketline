package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistingVenue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ExistingVenue
public class VenueDetailDto {

    private long id;
    private String name;
    private String street;
    private String city;
    private String country;
    private String zipcode;

}

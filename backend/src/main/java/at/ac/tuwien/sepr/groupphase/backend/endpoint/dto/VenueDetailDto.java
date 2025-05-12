package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistingVenue;

@ExistingVenue
public class VenueDetailDto {
    private long id;
    //other fields

    public VenueDetailDto() {}

    public VenueDetailDto(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }


}

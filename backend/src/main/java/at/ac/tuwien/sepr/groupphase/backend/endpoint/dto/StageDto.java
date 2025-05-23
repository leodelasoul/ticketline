package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StageDto {

    private Long id;

    @NotNull(message = "Stage name must not be null")
    @NotBlank(message = "Stage name must not be blank")
    @Size(max = 255, message = "Stage name must not exceed 255 characters")
    private String name;

    @NotNull(message = "Venue ID must not be null")
    private Long venueId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getVenueId() {
        return venueId;
    }

    public void setVenueId(Long venueId) {
        this.venueId = venueId;
    }

    @Override
    public String toString() {
        return "StageDto{" 
            + "id=" + id 
            + ", name='" + name + "'"
            + ", venueId=" + venueId 
            + '}';
    }
}
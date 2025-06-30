package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidationGroups;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistVenueId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StageWithSectorsAndSeatsDto {

    private Long id;

    @NotBlank(message = "Name must not be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Name must not be longer than " + MAX_NAME_LENGTH + " characters")
    private String name;

    @ExistVenueId(groups = ValidationGroups.Update.class)
    private Long venueId;

    private String venueName;

    private List<SectorWithSeatsDto> sectors;
}
package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class VenueAndStageDto {

    @NotNull(message = "Venue must not be null")
    @Valid
    private VenueDetailDto venue;

    @NotNull(message = "Stage must not be null")
    @Valid
    private StageWithSectorsAndSeatsDto stage;
}
package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistEventId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistStageId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StageDetailDto {

    @NotNull(message = "Stage Id can't be null")
    @ExistStageId
    private Long id;

    @NotNull(message = "Stage name must not be null")
    @NotBlank(message = "Stage name must not be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Stage name must not exceed " + MAX_NAME_LENGTH + " characters")
    private String name;

    @NotNull(message = "Venue ID must not be null")
    private Long venueId;
}
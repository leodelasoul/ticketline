package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentVenue;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistEventId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistStageId;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ConsistentVenue
public class PerformanceMinimalDto {
    @NotNull(message = "stage cannot be null")
    @ExistStageId
    private long stageId;
    @NotNull(message = "event cannot be null")
    @ExistEventId
    private long eventId;
}

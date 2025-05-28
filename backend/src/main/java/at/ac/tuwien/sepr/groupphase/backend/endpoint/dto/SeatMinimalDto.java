package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistStageId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumn;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@UniqueStageRowColumn
public class SeatMinimalDto {
    //Can be removed
    @NotNull(message = "stage can't be null")
    @ExistStageId
    private long stageId;
    @Positive(message = "seat number needs to be positiv")
    @NotNull(message = "Seat number cant be null")
    private int columnNumber;
    @Positive(message = "seat row needs to be positive")
    @NotNull(message = "seat number cant be null")
    private int rowNumber;

    public long getId() {
        return 0;
    }
}

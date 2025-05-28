package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentStage;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSeatId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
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
@ConsistentStage
@UniquePerformanceSeatWhenActiveStatus
public class ReservationMinimalDto {
    //can be removed
    @NotNull(message = "performance can't be null")
    @ExistPerformanceId
    private long performanceId;
    @NotNull(message = "seat can't be null")
    @ExistSeatId
    private long seatId;
    @NotNull(message = "reservation status can't be null")
    private ReservationStatus status;

    public long getId() {
        return 0;
    }
}

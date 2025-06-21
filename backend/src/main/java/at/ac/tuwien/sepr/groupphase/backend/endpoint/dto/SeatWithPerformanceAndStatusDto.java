package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSeatId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class SeatWithPerformanceAndStatusDto {
    @NotNull(message = "Seat ID cannot be null")
    @ExistSeatId
    private Long id;

    @NotNull(message = "Seat row cannot be null")
    @Positive(message = "Seat row needs to be positive")
    private Integer row;

    @NotNull(message = "Seat number cannot be null")
    @Positive(message = "Seat column needs to be positive")
    private Integer number;

    @NotNull(message = "Seat type cannot be null")
    private SeatType type;

    private ReservationStatus reservationStatus;

    @NotNull(message = "Performance ID cannot be null")
    @ExistPerformanceId
    private Long performanceId;

    @NotNull(message = "User ID cannot be null")
    private Long userId;
}

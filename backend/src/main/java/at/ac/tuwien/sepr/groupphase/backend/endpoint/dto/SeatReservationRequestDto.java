package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@UniquePerformanceSeatWhenActiveStatus
public class SeatReservationRequestDto {
    @Valid
    @NotNull(message = "Seats list cannot be null")
    @NotEmpty(message = "Seats list cannot be empty")
    private List<SeatWithPerformanceAndStatusDto> seats;
}
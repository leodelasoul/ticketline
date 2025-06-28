package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_SEATS_NUMBER;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@UniquePerformanceSeatWhenActiveStatus
public class SeatReservationRequestDto {
    @Valid
    @NotNull(message = "Seats list cannot be null")
    @NotEmpty(message = "Seats list cannot be empty")
    @Size(max = MAX_SEATS_NUMBER, message = "Only " + MAX_SEATS_NUMBER + " seats can be reserved at one time")
    private List<SeatWithPerformanceAndStatusDto> seats;
}
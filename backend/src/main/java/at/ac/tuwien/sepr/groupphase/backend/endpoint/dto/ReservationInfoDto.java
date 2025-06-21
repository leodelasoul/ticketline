package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationInfoDto {

    @ExistPerformanceId
    private Long performanceId;

    @NotBlank(message = "ReservationNumber cannot be blank")
    private Long reservationNumber;

    @Valid
    private List<SeatWithReservationIdDto> seats;
}

package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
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
public class ReservationInfoDto {

    @ExistPerformanceId
    private Long performanceId;

    @NotBlank(message = "ReservationNumber cannot be blank")
    private Long reservationNumber;

    @Valid
    private List<SeatWithReservationIdDto> seats;
}

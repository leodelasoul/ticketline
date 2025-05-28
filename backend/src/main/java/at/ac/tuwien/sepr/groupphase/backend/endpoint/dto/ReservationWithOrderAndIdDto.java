package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.OrderOnlyWhenBoughtOrCacelled;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@OrderOnlyWhenBoughtOrCacelled
public class ReservationWithOrderAndIdDto extends ReservationMinimalDto {
    //can be removed
    private long orderId;
    @NotNull(message = "Reservation id cannot be null")
    private long id;
}

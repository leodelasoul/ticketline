package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.OrderOnlyWhenBoughtOrCacelled;
import jakarta.validation.constraints.NotNull;

@OrderOnlyWhenBoughtOrCacelled
public class ReservationWithOrderAndIdDto extends ReservationMinimalDto {

    private long orderId;
    @NotNull(message = "Reservation id cannot be null")
    private long id;

    public ReservationWithOrderAndIdDto() {
    }

    public ReservationWithOrderAndIdDto(long performanceId, long seatId, long orderId, ReservationStatus status) {
        super(performanceId, seatId, status);
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}

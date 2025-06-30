package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSeatId;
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
public class SeatWithReservationIdDto {

    @NotNull(message = "Seat id cant be null")
    @ExistSeatId
    private Long seatId;

    @Positive(message = "seat number needs to be positiv")
    @NotNull(message = "Seat number cant be null")
    private int columnNumber;

    @Positive(message = "seat row needs to be positive")
    @NotNull(message = "seat number cant be null")
    private int rowNumber;

    @NotNull(message = "Seat type cant be null")
    private SeatType seatType;

    @NotNull(message = "Sector name cant be null")
    private String sectorName;

    @NotNull(message = "Reservarion id cant be null")
    private Long reservationId;

    private Float price;


}

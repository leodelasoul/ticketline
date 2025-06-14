package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithReservationIdDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {


    public SeatWithReservationIdDto seatWithReservationIdDto(Seat seat, long reservationId, Float price) {

        return SeatWithReservationIdDto.builder()
            .rowNumber(seat.getRowNumber())
            .columnNumber(seat.getColumnNumber())
            .seatType(seat.getType())
            .sectorName(seat.getSector().getName())
            .reservationId(reservationId)
            .seatId(seat.getId())
            .price(price)
            .build();
    }
}

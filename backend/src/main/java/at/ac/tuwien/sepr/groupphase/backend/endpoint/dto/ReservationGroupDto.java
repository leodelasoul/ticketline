package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import java.time.LocalDateTime;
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
public class ReservationGroupDto {

    private Long reservationNumber;
    private Long orderNumber; //orderId
    private ReservationStatus reservationStatus;
    private String artistName;
    private VenueDetailDto venue;
    private Long eventId;
    private String eventName;
    private Boolean hasImage;
    private EventType eventType;
    private LocalDateTime startTime;
    private List<SeatWithReservationIdDto> seats;
    private LocalDateTime reservationTimeStamp;
    private Long performanceId;


}

package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistEventId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistOrderId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistReservationId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistReservationNumber;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistVenueId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidEventType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidReservationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.lang.Nullable;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationGroupDto {
    @ExistReservationNumber
    private Long reservationNumber;

    @ExistOrderId
    private Long orderNumber;

    @NotNull
    @ValidReservationStatus
    private ReservationStatus reservationStatus;

    @NotNull
    private String artistName;

    @Valid
    private VenueDetailDto venue;

    @Valid
    private Long eventId;

    @NotNull
    @NotBlank
    private String eventName;

    @NotNull
    private Boolean hasImage;

    @ValidEventType
    private EventType eventType;

    @Future
    private LocalDateTime startTime;

    @Valid
    private List<SeatWithReservationIdDto> seats;

    @NotNull
    @PastOrPresent
    private LocalDateTime reservationTimeStamp;

    @ExistPerformanceId
    private Long performanceId;

    @Nullable
    private Long userId;
}

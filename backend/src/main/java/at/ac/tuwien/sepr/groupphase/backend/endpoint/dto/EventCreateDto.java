package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.StagesBelongToVenue;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidEventType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EVENT_DESCRIPTION_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EVENT_NAME_LENGTH;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@StagesBelongToVenue
public class EventCreateDto {

    @Size(max = MAX_EVENT_NAME_LENGTH, message = "Event Title cannot exceed " + MAX_EVENT_NAME_LENGTH + " characters")
    @NotNull(message = "Event title cannot be empty")
    @NotBlank(message = "Event title cannot be blank")
    private String title;

    @Size(max = MAX_EVENT_DESCRIPTION_LENGTH, message = "Event Description cannot exceed " + MAX_EVENT_DESCRIPTION_LENGTH + " characters")
    private String description;

    @NotNull(message = "cannot be null")
    @ValidEventType
    private EventType eventType;

    @NotNull(message = "venue cannot be null")
    @Valid
    private VenueDetailDto venue;

    @NotNull(message = "performances cannot be null")
    @NotEmpty(message = "performances cannot be empty")
    @Valid
    private List<PerformanceCreateDto> performances;

}

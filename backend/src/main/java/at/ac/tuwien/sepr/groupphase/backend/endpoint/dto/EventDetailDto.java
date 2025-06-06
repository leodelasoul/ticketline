package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DTO for detailed event information.
 * Contains all relevant information about an event for display purposes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDetailDto {

    private Long id;
    private String name;
    private String description;
    private EventType type;
    private Boolean hasImage;
    private Float lowestPrice;
    private LocalDateTime firstPerformanceDate;
    private LocalDateTime lastPerformanceDate;
    private Long numberOfPerformances;
    private VenueDetailDto venue;
}
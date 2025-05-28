package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    /**
     * Constructor that takes all fields except hasImage, which is derived from the image byte array.
     *
     * @param id                   the event ID
     * @param name                 the event name
     * @param description          the event description
     * @param type                 the event type
     * @param image                the event image as byte array
     * @param lowestPrice          the lowest price for any performance of this event
     * @param firstPerformanceDate the date of the first performance
     * @param lastPerformanceDate  the date of the last performance
     * @param numberOfPerformances the total number of performances for this event
     * @param venue                the venue where the event takes place
     */
    public EventDetailDto(Long id, String name, String description, EventType type,
                          byte[] image, Float lowestPrice,
                          LocalDateTime firstPerformanceDate,
                          LocalDateTime lastPerformanceDate,
                          Long numberOfPerformances, VenueDetailDto venue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.hasImage = image != null;
        this.lowestPrice = lowestPrice;
        this.firstPerformanceDate = firstPerformanceDate;
        this.lastPerformanceDate = lastPerformanceDate;
        this.numberOfPerformances = numberOfPerformances;
        this.venue = venue;
    }

    @Override
    public String toString() {
        return "EventDetailDto{"
            + "id=" + id
            + ", name='" + name + "'"
            + ", description='" + description + "'"
            + ", type=" + type
            + ", hasImage=" + hasImage
            + ", lowestPrice=" + lowestPrice
            + ", firstPerformanceDate=" + firstPerformanceDate
            + ", lastPerformanceDate=" + lastPerformanceDate
            + ", numberOfPerformances=" + numberOfPerformances
            + ", venue=" + venue
            + '}';
    }
}
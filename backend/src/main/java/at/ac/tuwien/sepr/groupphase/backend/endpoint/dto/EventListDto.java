package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventListDto {

    private Long id;
    private String name;
    private String description;
    private EventType type;
    private Boolean hasImage;
    private Float lowestPrice;
    private LocalDateTime firstPerformanceDate;
    private LocalDateTime lastPerformanceDate;
    private Long numberOfPerformances;
    private String city;
    private String venueName;

    /**
     * Constructor that takes all fields except hasImage, which is derived from the image byte array.
     *
     * @param id                       the event ID
     * @param name                     the event name
     * @param description              the event description
     * @param type                     the event type
     * @param image                    the event image as byte array
     * @param lowestPrice              the lowest price for any performance of this event
     * @param firstPerformanceDateTime the date of the first performance
     * @param lastPerformanceDateTime  the date of the last performance
     * @param numberOfPerformances     the total number of performances for this event
     * @param city                     the city where the venue where the event takes place is
     * @param venueName                the name of the venue
     */
    public EventListDto(Long id, String name, String description, EventType type,
                        byte[] image, Float lowestPrice,
                        LocalDateTime firstPerformanceDateTime,
                        LocalDateTime lastPerformanceDateTime,
                        Long numberOfPerformances, String city, String venueName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.hasImage = image != null;
        this.lowestPrice = lowestPrice;
        this.firstPerformanceDate = firstPerformanceDateTime;
        this.lastPerformanceDate = lastPerformanceDateTime;
        this.numberOfPerformances = numberOfPerformances;
        this.city = city;
        this.venueName = venueName;
    }
}

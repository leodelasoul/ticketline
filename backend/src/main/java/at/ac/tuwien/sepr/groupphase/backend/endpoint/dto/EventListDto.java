package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventListDto {

    private Long id;
    private String name;
    private String description;
    private EventType type;
    private Boolean hasImage;
    private Double lowestPrice;
    private LocalDateTime firstPerformanceDate;
    private LocalDateTime lastPerformanceDate;
    private Long numberOfPerformances;
    private String city;
    private String venueName;


    public EventListDto(Long id, String name, String description, EventType type,
                        byte[] image, Double lowestPrice,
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

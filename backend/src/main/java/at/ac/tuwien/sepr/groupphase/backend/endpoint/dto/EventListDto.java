package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventListDto {

    //TODO Add Annotation Validation
    private Long id;
    private String name;
    private String description;
    private EventType type;
    private Boolean hasImage;
    private Double lowestPrice;
    private LocalDate firstPerformanceDate;
    private LocalDate lastPerformanceDate;
    private Long numberOfPerformances;
    private String city;
}

package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TopEventDto {

    private Long id;
    private String name;
    private EventType type;
    private boolean hasImage;
    private Long ticketsSold;
    private Float lowestPrice;


    public TopEventDto(Long id, String name, EventType eventType, byte[] image, Long ticketsSold, Float lowestPrice) {
        this.id = id;
        this.name = name;
        this.type = eventType;
        this.hasImage = image != null;
        this.ticketsSold = ticketsSold;
        this.lowestPrice = lowestPrice;
    }

}


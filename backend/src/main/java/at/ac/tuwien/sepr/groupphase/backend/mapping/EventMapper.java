package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public ImageDto toImageDto(Event event) {
        return new ImageDto(
            event.getImage(),
            event.getMimeType());
    }
}

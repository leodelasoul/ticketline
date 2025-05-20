package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.springframework.stereotype.Component;

@Component
public class PerformanceMapper {

    public ImageDto toImageDto(Performance performance) {
        return new ImageDto(
            performance.getImage(),
            performance.getMimeType());
    }



}

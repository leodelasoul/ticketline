package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Performance entities and DTOs.
 */
@Component
public class PerformanceMapper {

    /**
     * Converts a Performance entity to an ImageDto.
     *
     * @param performance the performance entity to convert
     * @return the image data transfer object
     */
    public ImageDto toImageDto(Performance performance) {
        if (performance == null) {
            return null;
        }
        
        return new ImageDto(
            performance.getImage(),
            performance.getMimeType()
        );
    }

    /**
     * Converts a Performance entity to a PerformanceMinimalDto.
     *
     * @param performance the performance entity to convert
     * @return the minimal performance data transfer object
     */
    public PerformanceMinimalDto toMinimalDto(Performance performance) {
        if (performance == null) {
            return null;
        }
        
        PerformanceMinimalDto dto = new PerformanceMinimalDto();
        dto.setStageId(performance.getStage().getId());
        dto.setEventId(performance.getEvent().getId());
        
        return dto;
    }
}
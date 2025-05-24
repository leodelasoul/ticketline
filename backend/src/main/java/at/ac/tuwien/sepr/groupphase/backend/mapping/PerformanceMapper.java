package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;

import java.util.List;
import java.util.stream.Collectors;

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

    /**
     * Converts a Performance entity to a PerformanceDetailDto.
     *
     * @param performance the performance entity to convert
     * @return the detailed performance data transfer object
     */
    public PerformanceDetailDto toDetailDto(Performance performance) {
        if (performance == null) {
            return null;
        }
        
        PerformanceDetailDto.ArtistMinimalDto artistDto = new PerformanceDetailDto.ArtistMinimalDto(
            performance.getArtist().getId(),
            performance.getArtist().getName()
        );
        
        List<PerformanceDetailDto.PriceMinimalDto> priceDtos = performance.getPrices().stream()
            .map(price -> new PerformanceDetailDto.PriceMinimalDto(
                price.getSector().getId(),
                price.getPrice(),
                price.getSector().getName()
            ))
            .collect(Collectors.toList());
        
        StageDto stageDto = new StageDto();
        stageDto.setId(performance.getStage().getId());
        stageDto.setName(performance.getStage().getName());
        
        return PerformanceDetailDto.builder()
            .id(performance.getId())
            .startTime(performance.getStartTime())
            .duration(performance.getDuration())
            .genre(performance.getGenre())
            .stage(stageDto)
            .eventId(performance.getEvent().getId())
            .artist(artistDto)
            .prices(priceDtos)
            .build();
    }
}
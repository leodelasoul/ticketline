package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArtistMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PriceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Performance entities and DTOs.
 */
@Component
public class PerformanceMapper {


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
        return PerformanceMinimalDto.builder()
            .stageId(performance.getStage().getId())
            .eventId(performance.getEvent().getId())
            .build();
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

        ArtistMinimalDto artistDto = new ArtistMinimalDto(
            performance.getArtist().getId(),
            performance.getArtist().getName()
        );

        List<PriceDetailDto> priceDtos = performance.getPrices().stream()
            .map(price -> new PriceDetailDto(
                price.getSector().getId(),
                price.getPrice(),
                price.getSector().getName()
            ))
            .collect(Collectors.toList());

        StageDetailDto stageDetailDto = new StageDetailDto();
        stageDetailDto.setId(performance.getStage().getId());
        stageDetailDto.setName(performance.getStage().getName());

        return PerformanceDetailDto.builder()
            .id(performance.getId())
            .startTime(performance.getStartTime())
            .duration(performance.getDuration())
            .genre(performance.getGenre())
            .stage(stageDetailDto)
            .eventId(performance.getEvent().getId())
            .artist(artistDto)
            .prices(priceDtos)
            .build();
    }

    public Performance toPerformanceEntity(PerformanceCreateDto dto, Artist artist, Stage stage, Event event) {

        return Performance.builder()
            .startTime(dto.getStartTime())
            .duration(dto.getDuration())
            .genre(dto.getGenre())
            .artist(artist)
            .stage(stage)
            .event(event)
            .build();
    }
}
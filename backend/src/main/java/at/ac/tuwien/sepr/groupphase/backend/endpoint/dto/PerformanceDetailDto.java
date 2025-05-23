package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for detailed performance information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceDetailDto {
    
    /**
     * The ID of the performance.
     */
    private Long id;
    
    /**
     * The start time of the performance.
     */
    private LocalDateTime startTime;
    
    /**
     * The duration of the performance in minutes.
     */
    private Integer duration;
    
    /**
     * The genre of the performance.
     */
    private String genre;
    
    /**
     * Information about the stage where the performance takes place.
     */
    private StageDto stage;
    
    /**
     * Information about the event to which the performance belongs.
     */
    private EventMinimalDto event;
    
    /**
     * Information about the artist performing.
     */
    private ArtistDto artist;
    
    /**
     * List of prices for different seating categories.
     */
    private List<PriceDto> prices;
    
    /**
     * Simple DTO for stage information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageDto {
        private Long id;
        private String name;
    }
    
    /**
     * Simple DTO for event information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventMinimalDto {
        private Long id;
        private String name;
    }
    
    /**
     * Simple DTO for artist information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArtistDto {
        private Long id;
        private String name;
    }
    
    /**
     * Simple DTO for price information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceDto {
        private Long id;
        private Double price;
        private String category;
    }
}
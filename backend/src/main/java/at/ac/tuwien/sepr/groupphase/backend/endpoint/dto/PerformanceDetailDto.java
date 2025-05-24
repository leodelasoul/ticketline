package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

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
    private Long eventId;
    
    /**
     * Information about the artist performing.
     */
    private ArtistMinimalDto artist;
    
    /**
     * List of prices for different seating categories.
     */
    private List<PriceMinimalDto> prices;
        
    /**
     * Simple DTO for artist information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArtistMinimalDto {
        private Long id;
        private String name;
    }
    
    /**
     * Simple DTO for price information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceMinimalDto {
        private Long id;
        private Float price;
        private String sector;
    }
}
package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class EventMapper {

    public ImageDto toImageDto(Event event) {
        return new ImageDto(
            event.getImage(),
            event.getMimeType());
    }

    /**
     * Maps an Event entity to an EventDetailDto.
     *
     * @param event the event entity to map
     * @return the mapped EventDetailDto
     */
    public EventDetailDto toDetailDto(Event event) {
        if (event == null) {
            return null;
        }
        
        // Calculate lowest price, first and last performance dates
        Float lowestPrice = null;
        LocalDateTime firstPerformanceDate = null;
        LocalDateTime lastPerformanceDate = null;
        Long numberOfPerformances = 0L;
        
        if (event.getPerformances() != null && !event.getPerformances().isEmpty()) {
            numberOfPerformances = (long) event.getPerformances().size();
            
            // Find first and last performance dates
            firstPerformanceDate = event.getPerformances().stream()
                .map(Performance::getStartTime)
                .filter(Objects::nonNull)
                .min(LocalDateTime::compareTo)
                .orElse(null);
                
            lastPerformanceDate = event.getPerformances().stream()
                .map(Performance::getStartTime)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);
                
            // Find lowest price of all performances
            lowestPrice = event.getPerformances().stream()
                .flatMap(p -> p.getPrices().stream())
                .map(Price::getPrice)
                .filter(Objects::nonNull)
                .min(Float::compareTo)
                .orElse(null);
        }
        
        // Map venue to VenueDto
        VenueDto venueDto = null;
        if (event.getVenue() != null) {
            venueDto = new VenueDto();
            venueDto.setId(event.getVenue().getId());
            venueDto.setName(event.getVenue().getName());
            venueDto.setStreet(event.getVenue().getStreet());
            venueDto.setCity(event.getVenue().getCity());
            venueDto.setCountry(event.getVenue().getCountry());
            venueDto.setZipCode(event.getVenue().getZipCode());
        }
        
        return new EventDetailDto(
            event.getId(),
            event.getName(),
            event.getDescription(),
            event.getType(),
            event.getImage(),
            lowestPrice,
            firstPerformanceDate,
            lastPerformanceDate,
            numberOfPerformances,
            venueDto
        );
    }

}
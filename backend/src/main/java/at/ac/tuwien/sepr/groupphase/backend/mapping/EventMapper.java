package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.Objects;

import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public ImageDto toImageDto(Event event) {
        return ImageDto.builder()
            .image(event.getImage())
            .mimeType(event.getMimeType())
            .build();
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

        // Map venue to VenueDetailDto
        VenueDetailDto venueDetailDto = null;
        if (event.getVenue() != null) {
            venueDetailDto = new VenueDetailDto();
            venueDetailDto.setId(event.getVenue().getId());
            venueDetailDto.setName(event.getVenue().getName());
            venueDetailDto.setStreet(event.getVenue().getStreet());
            venueDetailDto.setCity(event.getVenue().getCity());
            venueDetailDto.setCountry(event.getVenue().getCountry());
            venueDetailDto.setZipCode(event.getVenue().getZipCode());
        }

        return EventDetailDto.builder()
            .id(event.getId())
            .name(event.getName())
            .description(event.getDescription())
            .firstPerformanceDate(firstPerformanceDate)
            .lastPerformanceDate(lastPerformanceDate)
            .numberOfPerformances(numberOfPerformances)
            .lowestPrice(lowestPrice)
            .venue(venueDetailDto)
            .type(event.getType())
            .hasImage(event.getImage() != null)
            .build();
    }

    /**
     * Maps an Event entity to an EventListDto for list views.
     *
     * @param event the event entity to map
     * @return the mapped EventListDto
     */
    public static EventListDto toEventListDto(Event event) {
        if (event == null) {
            return null;
        }

        Float lowestPrice = null;
        LocalDateTime firstDate = null;
        LocalDateTime lastDate  = null;
        Long count = 0L;

        if (event.getPerformances() != null && !event.getPerformances().isEmpty()) {
            count = (long) event.getPerformances().size();

            firstDate = event.getPerformances().stream()
                .map(Performance::getStartTime)
                .filter(Objects::nonNull)
                .min(LocalDateTime::compareTo)
                .orElse(null);

            lastDate = event.getPerformances().stream()
                .map(Performance::getStartTime)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

            lowestPrice = event.getPerformances().stream()
                .flatMap(p -> p.getPrices().stream())
                .map(Price::getPrice)
                .filter(Objects::nonNull)
                .min(Float::compareTo)
                .orElse(null);
        }

        return EventListDto.builder()
            .id(event.getId())
            .name(event.getName())
            .description(event.getDescription())
            .type(event.getType())
            .hasImage(event.getImage() != null)
            .lowestPrice(lowestPrice)
            .firstPerformanceDate(firstDate)
            .lastPerformanceDate(lastDate)
            .numberOfPerformances(count)
            .city(event.getVenue().getCity())
            .venueName(event.getVenue().getName())
            .build();
    }

    public Event toEventEntity(EventCreateDto dto, Venue venue) {
        //TODO change EventTYPE
        return Event.builder()
            .name(dto.getTitle())
            .description(dto.getDescription())
            .type(EventType.THEATER)
            .venue(venue)
            .build();
    }

}
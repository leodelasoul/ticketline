package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class EventMapper {

    public ImageDto toImageDto(Event event) {
        return new ImageDto(
            event.getImage(),
            event.getMimeType());
    }


    public EventListDto toListDto(Event event) {
        var performances = event.getPerformances();

        LocalDate firstDate = performances.stream()
            .map(p -> p.getStartTime().toLocalDate())
            .min(LocalDate::compareTo)
            .orElse(null);

        LocalDate lastDate = performances.stream()
            .map(p -> p.getStartTime().toLocalDate())
            .max(LocalDate::compareTo)
            .orElse(null);

        Double lowestPrice = performances.stream()
            .flatMap(p -> p.getPrices().stream())
            .mapToDouble(Price::getPrice)
            .min()
            .orElse(0.0);

        Long numberOfPerformances = (long) performances.size();

        Boolean hasImage = event.getImage() != null;


        return new EventListDto(
            event.getId(),
            event.getName(),
            event.getDescription(),
            event.getType(),
            hasImage,
            lowestPrice,
            firstDate,
            lastDate,
            numberOfPerformances,
            event.getVenue().getCity()
        );
    }



}

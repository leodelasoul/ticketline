package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VenueMapper {

    /**
     * Converts a venue entity to a venue DTO.
     *
     * @param venue the venue entity to convert
     * @return the converted venue DTO
     */
    public VenueDto venueToVenueDto(Venue venue) {
        if (venue == null) {
            return null;
        }

        VenueDto venueDto = new VenueDto();
        venueDto.setId(venue.getId());
        venueDto.setName(venue.getName());
        venueDto.setStreet(venue.getStreet());
        venueDto.setCity(venue.getCity());
        venueDto.setCountry(venue.getCountry());
        venueDto.setZipCode(venue.getZipCode());

        return venueDto;
    }

    /**
     * Converts a list of venue entities to a list of venue DTOs.
     *
     * @param venues the list of venue entities to convert
     * @return the converted list of venue DTOs
     */
    public List<VenueDto> venueToVenueDto(List<Venue> venues) {
        return venues.stream()
            .map(this::venueToVenueDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Converts a venue DTO to a venue entity.
     *
     * @param venueDto the venue DTO to convert
     * @return the converted venue entity
     */
    public Venue venueDtoToVenue(VenueDto venueDto) {
        if (venueDto == null) {
            return null;
        }

        Venue venue = new Venue();
        venue.setId(venueDto.getId());
        venue.setName(venueDto.getName());
        venue.setStreet(venueDto.getStreet());
        venue.setCity(venueDto.getCity());
        venue.setCountry(venueDto.getCountry());
        venue.setZipCode(venueDto.getZipCode());

        return venue;
    }
}
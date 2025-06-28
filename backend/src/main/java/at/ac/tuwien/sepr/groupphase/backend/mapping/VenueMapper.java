package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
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
    public VenueDetailDto venueToVenueDto(Venue venue) {
        if (venue == null) {
            return null;
        }
        return VenueDetailDto.builder()
            .id(venue.getId())
            .name(venue.getName())
            .street(venue.getStreet())
            .city(venue.getCity())
            .country(venue.getCountry())
            .zipCode(venue.getZipCode())
            .build();
    }

    /**
     * Converts a list of venue entities to a list of venue DTOs.
     *
     * @param venues the list of venue entities to convert
     * @return the converted list of venue DTOs
     */
    public List<VenueDetailDto> venueToVenueDto(List<Venue> venues) {
        return venues.stream()
            .map(this::venueToVenueDto)
            .collect(Collectors.toList());
    }

    /**
     * Converts a venue DTO to a venue entity.
     *
     * @param venueDetailDto the venue DTO to convert
     * @return the converted venue entity
     */
    public Venue venueDtoToVenue(VenueDetailDto venueDetailDto) {
        if (venueDetailDto == null) {
            return null;
        }
        return Venue.builder()
            .id(venueDetailDto.getId())
            .name(venueDetailDto.getName())
            .street(venueDetailDto.getStreet())
            .city(venueDetailDto.getCity())
            .country(venueDetailDto.getCountry())
            .zipCode(venueDetailDto.getZipCode())
            .build();
    }

    /**
     * Maps a VenueDetailDto to a Venue entity.
     *
     * @param venueDetailDto the venue DTO to map
     * @return the mapped venue entity
     */
    public Venue venueDetailDtoToVenue(VenueDetailDto venueDetailDto) {
        if (venueDetailDto == null) {
            return null;
        }

        Venue venue = new Venue();
        venue.setId(venueDetailDto.getId());
        venue.setName(venueDetailDto.getName());
        venue.setStreet(venueDetailDto.getStreet());
        venue.setCity(venueDetailDto.getCity());
        venue.setCountry(venueDetailDto.getCountry());
        venue.setZipCode(venueDetailDto.getZipCode());

        return venue;
    }

    /**
     * Maps a Venue entity to a VenueDetailDto.
     *
     * @param venue the venue entity to map
     * @return the mapped venue DTO
     */
    public VenueDetailDto venueToVenueDetailDto(Venue venue) {
        if (venue == null) {
            return null;
        }

        return VenueDetailDto.builder()
            .id(venue.getId())
            .name(venue.getName())
            .street(venue.getStreet())
            .city(venue.getCity())
            .country(venue.getCountry())
            .zipCode(venue.getZipCode())
            .build();
    }
}
package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArtistMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ArtistMapper {

    public ArtistMinimalDto toArtistMinimalDto(Artist artist) {
        if (artist == null) {
            return null;
        }
        return ArtistMinimalDto.builder().id(artist.getId()).name(artist.getName()).build();
    }

    public List<ArtistMinimalDto> toArtistMinimalDto(List<Artist> artists) {
        if (artists == null) {
            return List.of();
        }

        return artists.stream().map(this::toArtistMinimalDto).collect(Collectors.toList());


    }


}

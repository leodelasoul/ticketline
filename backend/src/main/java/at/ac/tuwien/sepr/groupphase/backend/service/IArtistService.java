package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArtistMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;

import java.util.List;



public interface IArtistService {


    /**
     * search for artist.
     *
     * @param searchTerm to search artists name.
     * @return list of matching artists
     */
    List<ArtistMinimalDto> searchArtist(String searchTerm);

}

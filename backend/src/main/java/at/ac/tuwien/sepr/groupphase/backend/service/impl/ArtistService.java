package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ArtistMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.mapping.ArtistMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IArtistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Service
public class ArtistService implements IArtistService {


    private final ArtistRepository artistRepository;
    private final ArtistMapper artistMapper;

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    @Autowired
    public ArtistService(ArtistRepository artistRepository, ArtistMapper artistMapper) {
        this.artistRepository = artistRepository;
        this.artistMapper = artistMapper;
    }


    @Override
    public List<ArtistMinimalDto> searchArtist(String searchTerm) {
        LOGGER.debug("Search for artist with searchterm {}", searchTerm);
        return artistMapper.toArtistMinimalDto(artistRepository.search(searchTerm));
    }

}

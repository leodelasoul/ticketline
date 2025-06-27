package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.VenueMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IVenueService;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VenueService implements IVenueService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;

    public VenueService(VenueRepository venueRepository, VenueMapper venueMapper) {
        this.venueRepository = venueRepository;
        this.venueMapper = venueMapper;
    }

    @Override
    public List<VenueDetailDto> getAllVenues() {
        LOGGER.debug("Get all venues");
        List<Venue> venues = venueRepository.findAll();
        return venueMapper.venueToVenueDto(venues);
    }

    @Override
    public VenueDetailDto getVenueById(Long id) {
        LOGGER.debug("Get venue with id {}", id);
        if (id == null) {
            throw new IllegalArgumentException("Venue ID cannot be null");
        }
        Venue venue = venueRepository.findVenueById(id);
        if (venue == null) {
            throw new NotFoundException(String.format("Could not find venue with id %s", id));
        }
        return venueMapper.venueToVenueDto(venue);
    }

    @Override
    @Transactional
    public VenueDetailDto updateVenue(VenueDetailDto venueDetailDto) throws NotFoundException {
        LOGGER.debug("Update venue {}", venueDetailDto);

        if (! venueRepository.existsById(venueDetailDto.getId())) {
            throw new NotFoundException(String.format("Could not find venue with id %d", venueDetailDto.getId()));
        }

        Venue venue = venueMapper.venueDtoToVenue(venueDetailDto);
        Venue updatedVenue = venueRepository.save(venue);
        return venueMapper.venueToVenueDto(updatedVenue);
    }

    @Override
    public List<VenueDetailDto> searchVenues(String searchTerm) {
        LOGGER.debug("Search for venues with searchterm {}", searchTerm);
        return venueMapper.venueToVenueDto(venueRepository.search(searchTerm));
    }
}
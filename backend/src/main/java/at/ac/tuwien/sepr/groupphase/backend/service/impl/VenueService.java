package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorWithSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueAndStageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapping.VenueMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IVenueService;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;

@Service
public class VenueService implements IVenueService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;
    private final SectorRepository sectorRepository;
    private final SeatRepository seatRepository;
    private final VenueMapper venueMapper;
    private final StageMapper stageMapper;

    public VenueService(VenueRepository venueRepository, StageRepository stageRepository,
                        SectorRepository sectorRepository, SeatRepository seatRepository,
                        VenueMapper venueMapper, StageMapper stageMapper) {
        this.venueRepository = venueRepository;
        this.stageRepository = stageRepository;
        this.sectorRepository = sectorRepository;
        this.seatRepository = seatRepository;
        this.venueMapper = venueMapper;
        this.stageMapper = stageMapper;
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

    @Override
    @Transactional
    public VenueAndStageDto createVenueWithStage(VenueAndStageDto venueAndStageDto) throws ValidationException {
        LOGGER.debug("Creating venue with stage: {}", venueAndStageDto);
        
        // Venue
        Venue venue = venueMapper.venueDetailDtoToVenue(venueAndStageDto.getVenue());
        venue.setId(null);
        venue = venueRepository.save(venue);
        LOGGER.debug("Created venue: {}", venue);
        
        // Stage
        Stage stage = new Stage();
        stage.setId(null);
        stage.setName(venueAndStageDto.getStage().getName());
        stage.setVenue(venue);
        stage = stageRepository.save(stage);
        LOGGER.debug("Created stage: {}", stage);
        
        // Sectors and seats
        List<Sector> sectors = new ArrayList<>();
        if (venueAndStageDto.getStage().getSectors() != null) {
            for (SectorWithSeatsDto sectorDto : venueAndStageDto.getStage().getSectors()) {

                // Sector
                Sector sector = new Sector();
                sector.setName(sectorDto.getName());
                sector = sectorRepository.save(sector);
                sectors.add(sector);
                LOGGER.debug("Created sector: {}", sector);
                
                // Seats
                if (sectorDto.getSeats() != null) {
                    List<Seat> seats = new ArrayList<>();
                    
                    for (SeatDto seatDto : sectorDto.getSeats()) {
                        
                        Seat seat = new Seat();
                        seat.setRowNumber(seatDto.getRowNumber());
                        seat.setColumnNumber(seatDto.getColumnNumber());
                        seat.setType(seatDto.getType());
                        seat.setSector(sector);
                        seat.setStage(stage);
                        seats.add(seat);
                    }
                    
                    if (!seats.isEmpty()) {
                        seatRepository.saveAll(seats);
                        LOGGER.debug("Created {} seats for sector {}", seats.size(), sector.getId());
                    }
                }
            }
        }
        
        stage = stageRepository.findById(stage.getId()).orElseThrow();
        
        VenueDetailDto venueDetailDto = venueMapper.venueToVenueDetailDto(venue);
        StageWithSectorsAndSeatsDto stageDto = stageMapper.stageToStageWithSectorsAndSeatsDto(stage);
        
        return VenueAndStageDto.builder()
            .venue(venueDetailDto)
            .stage(stageDto)
            .build();
    }
}
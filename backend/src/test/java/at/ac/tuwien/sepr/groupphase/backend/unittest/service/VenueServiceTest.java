package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorWithSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueAndStageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapping.VenueMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.VenueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class VenueServiceTest {

    @Mock
    private VenueRepository venueRepository;

    @Mock
    private StageRepository stageRepository;

    @Mock
    private SectorRepository sectorRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private VenueMapper venueMapper;

    @Mock
    private StageMapper stageMapper;

    private VenueService venueService;

    @BeforeEach
    void setUp() {
        venueService = new VenueService(venueRepository, stageRepository, sectorRepository, seatRepository, venueMapper, stageMapper);
    }

    @Test
    void getAllVenues_shouldReturnAllVenues() {
        Venue venue1 = new Venue();
        venue1.setId(1L);
        venue1.setName("Venue 1");

        Venue venue2 = new Venue();
        venue2.setId(2L);
        venue2.setName("Venue 2");

        List<Venue> venues = Arrays.asList(venue1, venue2);

        VenueDetailDto venueDetailDto1 = new VenueDetailDto();
        venueDetailDto1.setId(1L);
        venueDetailDto1.setName("Venue 1");

        VenueDetailDto venueDetailDto2 = new VenueDetailDto();
        venueDetailDto2.setId(2L);
        venueDetailDto2.setName("Venue 2");

        List<VenueDetailDto> expectedVenueDetailDtos = Arrays.asList(venueDetailDto1, venueDetailDto2);

        when(venueRepository.findAll()).thenReturn(venues);
        when(venueMapper.venueToVenueDto(venues)).thenReturn(expectedVenueDetailDtos);

        List<VenueDetailDto> actualVenueDetailDtos = venueService.getAllVenues();

        assertEquals(expectedVenueDetailDtos, actualVenueDetailDtos);
        verify(venueRepository, times(1)).findAll();
        verify(venueMapper, times(1)).venueToVenueDto(venues);
    }

    @Test
    void getVenueById_withValidId_shouldReturnVenue() {
        Long venueId = 1L;
        Venue venue = new Venue();
        venue.setId(venueId);
        venue.setName("Test Venue");

        VenueDetailDto expectedVenueDetailDto = new VenueDetailDto();
        expectedVenueDetailDto.setId(venueId);
        expectedVenueDetailDto.setName("Test Venue");

        when(venueRepository.findVenueById(venueId)).thenReturn(venue);
        when(venueMapper.venueToVenueDto(venue)).thenReturn(expectedVenueDetailDto);

        VenueDetailDto actualVenueDetailDto = venueService.getVenueById(venueId);

        assertEquals(expectedVenueDetailDto, actualVenueDetailDto);
        verify(venueRepository, times(1)).findVenueById(venueId);
        verify(venueMapper, times(1)).venueToVenueDto(venue);
    }

    @Test
    void getVenueById_withNullId_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> venueService.getVenueById(null)
        );
        assertEquals("Venue ID cannot be null", exception.getMessage());
        verify(venueRepository, never()).findVenueById(any());
        verify(venueMapper, never()).venueToVenueDto(any(Venue.class));
    }

    @Test
    void getVenueById_withNonExistentId_shouldThrowNotFoundException() {
        Long nonExistentId = 999L;

        when(venueRepository.findVenueById(nonExistentId)).thenReturn(null);

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> venueService.getVenueById(nonExistentId)
        );
        assertEquals(String.format("Could not find venue with id %s", nonExistentId), exception.getMessage());
        verify(venueRepository, times(1)).findVenueById(nonExistentId);
        verify(venueMapper, never()).venueToVenueDto(any(Venue.class));
    }

    @Test
    void updateVenue_withValidVenue_shouldReturnUpdatedVenue() {
        Long venueId = 1L;
        VenueDetailDto inputVenueDetailDto = new VenueDetailDto();
        inputVenueDetailDto.setId(venueId);
        inputVenueDetailDto.setName("Updated Venue");

        Venue mappedVenue = new Venue();
        mappedVenue.setId(venueId);
        mappedVenue.setName("Updated Venue");

        Venue savedVenue = new Venue();
        savedVenue.setId(venueId);
        savedVenue.setName("Updated Venue");

        VenueDetailDto expectedVenueDetailDto = new VenueDetailDto();
        expectedVenueDetailDto.setId(venueId);
        expectedVenueDetailDto.setName("Updated Venue");

        when(venueRepository.existsById(venueId)).thenReturn(true);
        when(venueMapper.venueDtoToVenue(inputVenueDetailDto)).thenReturn(mappedVenue);
        when(venueRepository.save(mappedVenue)).thenReturn(savedVenue);
        when(venueMapper.venueToVenueDto(savedVenue)).thenReturn(expectedVenueDetailDto);

        VenueDetailDto actualVenueDetailDto = venueService.updateVenue(inputVenueDetailDto);

        assertEquals(expectedVenueDetailDto, actualVenueDetailDto);
        verify(venueRepository, times(1)).existsById(venueId);
        verify(venueMapper, times(1)).venueDtoToVenue(inputVenueDetailDto);
        verify(venueRepository, times(1)).save(mappedVenue);
        verify(venueMapper, times(1)).venueToVenueDto(savedVenue);
    }

    @Test
    void updateVenue_withNonExistentId_shouldThrowNotFoundException() {
        Long nonExistentId = 999L;
        VenueDetailDto venueDetailDto = new VenueDetailDto();
        venueDetailDto.setId(nonExistentId);
        venueDetailDto.setName("Non-existent Venue");

        when(venueRepository.existsById(nonExistentId)).thenReturn(false);

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> venueService.updateVenue(venueDetailDto)
        );
        assertEquals(String.format("Could not find venue with id %d", nonExistentId), exception.getMessage());
        verify(venueRepository, times(1)).existsById(nonExistentId);
        verify(venueMapper, never()).venueDtoToVenue(any(VenueDetailDto.class));
        verify(venueRepository, never()).save(any(Venue.class));
    }

    @Test
    void createVenueWithStage_withValidData_shouldReturnCreatedVenueAndStage() throws ValidationException {
        VenueDetailDto venueDto = new VenueDetailDto();
        venueDto.setName("Test Venue");
        venueDto.setStreet("Test Street");
        venueDto.setCity("Test City");

        SeatDto seatDto = new SeatDto();
        seatDto.setRowNumber(1);
        seatDto.setColumnNumber(1);
        seatDto.setType(SeatType.SEATING);

        List<SeatDto> seats = List.of(seatDto);

        SectorWithSeatsDto sectorDto = new SectorWithSeatsDto();
        sectorDto.setName("Test Sector");
        sectorDto.setSeats(seats);

        List<SectorWithSeatsDto> sectors = List.of(sectorDto);

        StageWithSectorsAndSeatsDto stageDto = new StageWithSectorsAndSeatsDto();
        stageDto.setName("Test Stage");
        stageDto.setSectors(sectors);

        VenueAndStageDto inputDto = VenueAndStageDto.builder()
                .venue(venueDto)
                .stage(stageDto)
                .build();

        // Mock venue 
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");

        when(venueMapper.venueDetailDtoToVenue(venueDto)).thenReturn(venue);
        when(venueRepository.save(venue)).thenReturn(venue);

        // Mock stage 
        Stage stage = new Stage();
        stage.setId(1L);
        stage.setName("Test Stage");
        stage.setVenue(venue);

        when(stageRepository.save(any(Stage.class))).thenReturn(stage);

        // Mock sector
        Sector sector = new Sector();
        sector.setId(1L);
        sector.setName("Test Sector");

        when(sectorRepository.save(any(Sector.class))).thenReturn(sector);

        // Mock seat 
        when(seatRepository.saveAll(anyList())).thenReturn(List.of(new Seat()));

        // Mock stage retrieval after creation
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        // Mock mapping to DTOs
        when(venueMapper.venueToVenueDetailDto(venue)).thenReturn(venueDto);
        when(stageMapper.stageToStageWithSectorsAndSeatsDto(stage)).thenReturn(stageDto);

        VenueAndStageDto result = venueService.createVenueWithStage(inputDto);

        assertNotNull(result);
        assertEquals(venueDto, result.getVenue());
        assertEquals(stageDto, result.getStage());

        verify(venueMapper).venueDetailDtoToVenue(venueDto);
        verify(venueRepository).save(venue);
        verify(stageRepository).save(any(Stage.class));
        verify(sectorRepository).save(any(Sector.class));
        verify(seatRepository).saveAll(anyList());
        verify(stageRepository).findById(1L);
        verify(venueMapper).venueToVenueDetailDto(venue);
        verify(stageMapper).stageToStageWithSectorsAndSeatsDto(stage);
    }

    @Test
    void createVenueWithStage_withNoSectors_shouldCreateVenueAndStageWithoutSectors() throws ValidationException {
        VenueDetailDto venueDto = new VenueDetailDto();
        venueDto.setName("Test Venue");

        StageWithSectorsAndSeatsDto stageDto = new StageWithSectorsAndSeatsDto();
        stageDto.setName("Test Stage");
        stageDto.setSectors(null);

        VenueAndStageDto inputDto = VenueAndStageDto.builder()
                .venue(venueDto)
                .stage(stageDto)
                .build();

        // Mock venue 
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");

        when(venueMapper.venueDetailDtoToVenue(venueDto)).thenReturn(venue);
        when(venueRepository.save(venue)).thenReturn(venue);

        // Mock stage 
        Stage stage = new Stage();
        stage.setId(1L);
        stage.setName("Test Stage");
        stage.setVenue(venue);

        when(stageRepository.save(any(Stage.class))).thenReturn(stage);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        // Mock mapping to DTOs
        when(venueMapper.venueToVenueDetailDto(venue)).thenReturn(venueDto);
        when(stageMapper.stageToStageWithSectorsAndSeatsDto(stage)).thenReturn(stageDto);

        VenueAndStageDto result = venueService.createVenueWithStage(inputDto);

        assertNotNull(result);
        assertEquals(venueDto, result.getVenue());
        assertEquals(stageDto, result.getStage());

        verify(venueMapper).venueDetailDtoToVenue(venueDto);
        verify(venueRepository).save(venue);
        verify(stageRepository).save(any(Stage.class));
        verify(sectorRepository, never()).save(any(Sector.class));
        verify(seatRepository, never()).saveAll(anyList());
        verify(stageRepository).findById(1L);
        verify(venueMapper).venueToVenueDetailDto(venue);
        verify(stageMapper).stageToStageWithSectorsAndSeatsDto(stage);
    }

    @Test
    void createVenueWithStage_withSectorsButNoSeats_shouldCreateVenueStageAndSectors() throws ValidationException {
        VenueDetailDto venueDto = new VenueDetailDto();
        venueDto.setName("Test Venue");

        SectorWithSeatsDto sectorDto = new SectorWithSeatsDto();
        sectorDto.setName("Test Sector");
        sectorDto.setSeats(null);

        List<SectorWithSeatsDto> sectors = List.of(sectorDto);

        StageWithSectorsAndSeatsDto stageDto = new StageWithSectorsAndSeatsDto();
        stageDto.setName("Test Stage");
        stageDto.setSectors(sectors);

        VenueAndStageDto inputDto = VenueAndStageDto.builder()
                .venue(venueDto)
                .stage(stageDto)
                .build();

        // Mock venue 
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");

        when(venueMapper.venueDetailDtoToVenue(venueDto)).thenReturn(venue);
        when(venueRepository.save(venue)).thenReturn(venue);

        // Mock stage
        Stage stage = new Stage();
        stage.setId(1L);
        stage.setName("Test Stage");
        stage.setVenue(venue);

        when(stageRepository.save(any(Stage.class))).thenReturn(stage);

        // Mock sector
        Sector sector = new Sector();
        sector.setId(1L);
        sector.setName("Test Sector");

        when(sectorRepository.save(any(Sector.class))).thenReturn(sector);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        // Mock mapping to DTOs
        when(venueMapper.venueToVenueDetailDto(venue)).thenReturn(venueDto);
        when(stageMapper.stageToStageWithSectorsAndSeatsDto(stage)).thenReturn(stageDto);

        VenueAndStageDto result = venueService.createVenueWithStage(inputDto);

        assertNotNull(result);
        assertEquals(venueDto, result.getVenue());
        assertEquals(stageDto, result.getStage());

        verify(venueMapper).venueDetailDtoToVenue(venueDto);
        verify(venueRepository).save(venue);
        verify(stageRepository).save(any(Stage.class));
        verify(sectorRepository).save(any(Sector.class));
        verify(seatRepository, never()).saveAll(anyList());
        verify(stageRepository).findById(1L);
        verify(venueMapper).venueToVenueDetailDto(venue);
        verify(stageMapper).stageToStageWithSectorsAndSeatsDto(stage);
    }

    @Test
    void createVenueWithStage_withEmptySeats_shouldCreateVenueStageAndSectorsWithoutSeats() throws ValidationException {
        VenueDetailDto venueDto = new VenueDetailDto();
        venueDto.setName("Test Venue");

        SectorWithSeatsDto sectorDto = new SectorWithSeatsDto();
        sectorDto.setName("Test Sector");
        sectorDto.setSeats(new ArrayList<>());

        List<SectorWithSeatsDto> sectors = List.of(sectorDto);

        StageWithSectorsAndSeatsDto stageDto = new StageWithSectorsAndSeatsDto();
        stageDto.setName("Test Stage");
        stageDto.setSectors(sectors);

        VenueAndStageDto inputDto = VenueAndStageDto.builder()
                .venue(venueDto)
                .stage(stageDto)
                .build();

        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");

        when(venueMapper.venueDetailDtoToVenue(venueDto)).thenReturn(venue);
        when(venueRepository.save(venue)).thenReturn(venue);

        Stage stage = new Stage();
        stage.setId(1L);
        stage.setName("Test Stage");
        stage.setVenue(venue);

        when(stageRepository.save(any(Stage.class))).thenReturn(stage);

        Sector sector = new Sector();
        sector.setId(1L);
        sector.setName("Test Sector");

        when(sectorRepository.save(any(Sector.class))).thenReturn(sector);
        when(stageRepository.findById(1L)).thenReturn(Optional.of(stage));

        when(venueMapper.venueToVenueDetailDto(venue)).thenReturn(venueDto);
        when(stageMapper.stageToStageWithSectorsAndSeatsDto(stage)).thenReturn(stageDto);

        VenueAndStageDto result = venueService.createVenueWithStage(inputDto);

        assertNotNull(result);
        assertEquals(venueDto, result.getVenue());
        assertEquals(stageDto, result.getStage());

        verify(venueMapper).venueDetailDtoToVenue(venueDto);
        verify(venueRepository).save(venue);
        verify(stageRepository).save(any(Stage.class));
        verify(sectorRepository).save(any(Sector.class));
        verify(seatRepository, never()).saveAll(anyList());
        verify(stageRepository).findById(1L);
        verify(venueMapper).venueToVenueDetailDto(venue);
        verify(stageMapper).stageToStageWithSectorsAndSeatsDto(stage);
    }
}
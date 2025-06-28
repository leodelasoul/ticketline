package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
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
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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
    private VenueMapper venueMapper;
    private VenueService venueService;
    private StageRepository stageRepository;
    private SectorRepository sectorRepository;
    private SeatRepository seatRepository;
    private StageMapper stageMapper;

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
}
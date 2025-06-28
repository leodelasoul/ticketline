package at.ac.tuwien.sepr.groupphase.backend.unittest.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class StageMapperTest {

    @Mock
    private SectorRepository sectorRepository;

    @InjectMocks
    private StageMapper stageMapper;

    @Test
    void stageToStageDto_withNullStage_shouldReturnNull() {
        StageDetailDto result = stageMapper.stageToStageDto((Stage) null);

        assertNull(result);
    }

    @Test
    void stageToStageDto_withValidStage_shouldReturnValidDto() {
        Venue venue = new Venue();
        venue.setId(1L);

        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");
        stage.setVenue(venue);

        StageDetailDto result = stageMapper.stageToStageDto(stage);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        assertEquals(1L, result.getVenueId());
    }

    @Test
    void stageToStageDto_withStageWithoutVenue_shouldReturnDtoWithoutVenueId() {
        // Arrange
        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");

        StageDetailDto result = stageMapper.stageToStageDto(stage);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        assertNull(result.getVenueId());
    }

    @Test
    void stageToStageDto_withNullStageList_shouldReturnNull() {
        List<StageDetailDto> result = stageMapper.stageToStageDto((List<Stage>) null);

        assertNull(result);
    }

    @Test
    void stageToStageDto_withValidStageList_shouldReturnValidDtoList() {
        Venue venue = new Venue();
        venue.setId(1L);

        Stage stage1 = new Stage();
        stage1.setId(2L);
        stage1.setName("Test Stage 1");
        stage1.setVenue(venue);

        Stage stage2 = new Stage();
        stage2.setId(3L);
        stage2.setName("Test Stage 2");
        stage2.setVenue(venue);

        List<Stage> stages = Arrays.asList(stage1, stage2);

        List<StageDetailDto> result = stageMapper.stageToStageDto(stages);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).getId());
        assertEquals("Test Stage 1", result.get(0).getName());
        assertEquals(1L, result.get(0).getVenueId());
        assertEquals(3L, result.get(1).getId());
        assertEquals("Test Stage 2", result.get(1).getName());
        assertEquals(1L, result.get(1).getVenueId());
    }

    @Test
    void testStageToString() {
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");

        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");
        stage.setVenue(venue);

        String toStringResult = stage.toString();

        String expected = "Stage{id=2, name='Test Stage', venue=" + venue + "}";
        assertEquals(expected, toStringResult);
    }

    @Test
    void stageToStageWithSectorsAndSeatsDto_withNullStage_shouldReturnNull() {
        StageWithSectorsAndSeatsDto result = stageMapper.stageToStageWithSectorsAndSeatsDto(null);
        
        assertNull(result);
    }

    @Test
    void stageToStageWithSectorsAndSeatsDto_withValidStage_shouldReturnValidDto() {
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");
        
        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");
        stage.setVenue(venue);
        
        Sector sector = new Sector();
        sector.setId(3L);
        sector.setName("Test Sector");
        
        Seat seat = new Seat();
        seat.setId(4L);
        seat.setRowNumber(1);
        seat.setColumnNumber(2);
        seat.setType(SeatType.SEATING);
        seat.setSector(sector);
        seat.setStage(stage);
        
        Set<Seat> seatSet = new HashSet<>();
        seatSet.add(seat);
        
        List<Seat> seatList = new ArrayList<>(seatSet);
        sector.setSeats(seatList);
        stage.setSeats(seatList);
        
        when(sectorRepository.findByStageId(stage.getId())).thenReturn(List.of(sector));
        
        StageWithSectorsAndSeatsDto result = stageMapper.stageToStageWithSectorsAndSeatsDto(stage);
        
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        assertEquals(1L, result.getVenueId());
        assertEquals("Test Venue", result.getVenueName());
        
        // sectors
        assertNotNull(result.getSectors());
        assertEquals(1, result.getSectors().size());
        
        StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto = result.getSectors().get(0);
        assertEquals(3L, sectorDto.getId());
        assertEquals("Test Sector", sectorDto.getName());
        
        // seats
        assertNotNull(sectorDto.getSeats());
        assertEquals(1, sectorDto.getSeats().size());
        
        StageWithSectorsAndSeatsDto.SeatDto seatDto = sectorDto.getSeats().get(0);
        assertEquals(4L, seatDto.getId());
        assertEquals(1, seatDto.getRowNumber());
        assertEquals(2, seatDto.getColumnNumber());
        assertEquals(SeatType.SEATING, seatDto.getType());
        assertEquals(3L, seatDto.getSectorId());
    }

    @Test
    void stageToStageWithSectorsAndSeatsDto_withStageWithoutVenue_shouldReturnDtoWithoutVenueInfo() {
        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");
        
        Sector sector = new Sector();
        sector.setId(3L);
        sector.setName("Test Sector");
        
        Seat seat = new Seat();
        seat.setId(4L);
        seat.setRowNumber(1);
        seat.setColumnNumber(2);
        seat.setType(SeatType.SEATING);
        seat.setSector(sector);
        seat.setStage(stage);
        
        Set<Seat> seatSet = new HashSet<>();
        seatSet.add(seat);
        sector.setSeats(new ArrayList<>(seatSet));
        stage.setSeats(new ArrayList<>(seatSet));
        
        when(sectorRepository.findByStageId(stage.getId())).thenReturn(List.of(sector));
        
        StageWithSectorsAndSeatsDto result = stageMapper.stageToStageWithSectorsAndSeatsDto(stage);
        
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        assertNull(result.getVenueId());
        assertNull(result.getVenueName());
        
        assertNotNull(result.getSectors());
        assertEquals(1, result.getSectors().size());
    }

    @Test
    void stageToStageWithSectorsAndSeatsDto_withStageWithoutSectors_shouldReturnDtoWithoutSectors() {
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");
        
        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");
        stage.setVenue(venue);
        
        stage.setSeats(new ArrayList<>());
        
        when(sectorRepository.findByStageId(stage.getId())).thenReturn(List.of());
        
        StageWithSectorsAndSeatsDto result = stageMapper.stageToStageWithSectorsAndSeatsDto(stage);
        
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        assertEquals(1L, result.getVenueId());
        assertEquals("Test Venue", result.getVenueName());
        
        assertTrue(result.getSectors() == null || result.getSectors().isEmpty());
    }

    @Test
    void stageToStageWithSectorsAndSeatsDto_withMultipleSectorsAndSeats_shouldMapCorrectly() {
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");
        
        Stage stage = new Stage();
        stage.setId(2L);
        stage.setName("Test Stage");
        stage.setVenue(venue);
        
        Sector sector1 = new Sector();
        sector1.setId(3L);
        sector1.setName("Sector 1");
        
        Sector sector2 = new Sector();
        sector2.setId(4L);
        sector2.setName("Sector 2");
        
        Seat seat1 = new Seat();
        seat1.setId(5L);
        seat1.setRowNumber(1);
        seat1.setColumnNumber(1);
        seat1.setType(SeatType.SEATING);
        seat1.setSector(sector1);
        seat1.setStage(stage);
        
        Seat seat2 = new Seat();
        seat2.setId(6L);
        seat2.setRowNumber(1);
        seat2.setColumnNumber(2);
        seat2.setType(SeatType.SEATING);
        seat2.setSector(sector1);
        seat2.setStage(stage);
        
        Seat seat3 = new Seat();
        seat3.setId(7L);
        seat3.setRowNumber(2);
        seat3.setColumnNumber(1);
        seat3.setType(SeatType.STANDING);
        seat3.setSector(sector2);
        seat3.setStage(stage);
        
        List<Seat> sector1Seats = new ArrayList<>();
        sector1Seats.add(seat1);
        sector1Seats.add(seat2);
        sector1.setSeats(sector1Seats);
        
        List<Seat> sector2Seats = new ArrayList<>();
        sector2Seats.add(seat3);
        sector2.setSeats(sector2Seats);
        
        List<Seat> allSeats = new ArrayList<>();
        allSeats.addAll(sector1Seats);
        allSeats.addAll(sector2Seats);
        stage.setSeats(allSeats);
        
        when(sectorRepository.findByStageId(stage.getId())).thenReturn(List.of(sector1, sector2));
        
        StageWithSectorsAndSeatsDto result = stageMapper.stageToStageWithSectorsAndSeatsDto(stage);
        
        // basics
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        
        // sectors
        assertNotNull(result.getSectors());
        assertEquals(2, result.getSectors().size());
        
        // sort sectors by ID
        List<StageWithSectorsAndSeatsDto.SectorWithSeatsDto> sortedSectors = result.getSectors().stream()
            .sorted(Comparator.comparing(StageWithSectorsAndSeatsDto.SectorWithSeatsDto::getId))
            .collect(Collectors.toList());
        
        // first sector
        StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto1 = sortedSectors.get(0);
        assertEquals(3L, sectorDto1.getId());
        assertEquals("Sector 1", sectorDto1.getName());
        assertEquals(2, sectorDto1.getSeats().size());
        
        // sort seats by ID
        List<StageWithSectorsAndSeatsDto.SeatDto> sortedSeats1 = sectorDto1.getSeats().stream()
            .sorted(Comparator.comparing(StageWithSectorsAndSeatsDto.SeatDto::getId))
            .collect(Collectors.toList());
        
        assertEquals(5L, sortedSeats1.get(0).getId());
        assertEquals(6L, sortedSeats1.get(1).getId());
        
        // second sector
        StageWithSectorsAndSeatsDto.SectorWithSeatsDto sectorDto2 = sortedSectors.get(1);
        assertEquals(4L, sectorDto2.getId());
        assertEquals("Sector 2", sectorDto2.getName());
        assertEquals(1, sectorDto2.getSeats().size());
        assertEquals(7L, sectorDto2.getSeats().get(0).getId());
        assertEquals(SeatType.STANDING, sectorDto2.getSeats().get(0).getType());
    }
}
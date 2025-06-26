package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.StageEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.ISectorService;
import at.ac.tuwien.sepr.groupphase.backend.service.IStageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@Order(8)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles({"test"})
public class StageEndpointTest {

    @Mock
    private IStageService stageService;

    @Mock
    private ISectorService sectorService;

    @InjectMocks
    private StageEndpoint stageEndpoint;


    private StageDetailDto stageDetailDto1;
    private StageDetailDto stageDetailDto2;
    private List<StageDetailDto> stageDetailDtoList;
    private SectorDto sectorDto1;
    private SectorDto sectorDto2;
    private List<SectorDto> sectorDtoList;



    @BeforeEach
    void setUp() {
        stageDetailDto1 = new StageDetailDto();
        stageDetailDto1.setId(1L);
        stageDetailDto1.setName("Stage 1");
        stageDetailDto1.setVenueId(2L);

        stageDetailDto2 = new StageDetailDto();
        stageDetailDto2.setId(2L);
        stageDetailDto2.setName("Stage 2");
        stageDetailDto2.setVenueId(3L);

        stageDetailDtoList = Arrays.asList(stageDetailDto1, stageDetailDto2);

        sectorDto1 = new SectorDto();
        sectorDto1.setId(1L);
        sectorDto1.setName("Sector 1");

        sectorDto2 = new SectorDto();
        sectorDto2.setId(2L);
        sectorDto2.setName("Sector 2");

        sectorDtoList = Arrays.asList(sectorDto1, sectorDto2);
    }

    @SuppressWarnings("null")
    @Test
    void getAllStages_shouldReturnAllStages() {
        when(stageService.getAllStages()).thenReturn(stageDetailDtoList);

        ResponseEntity<List<StageDetailDto>> response = stageEndpoint.getAllStages();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(stageDetailDtoList, response.getBody());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void getStageById_withValidId_shouldReturnStage() {
        when(stageService.getStageById(1L)).thenReturn(stageDetailDto1);

        ResponseEntity<StageDetailDto> response = stageEndpoint.getStageById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(stageDetailDto1, response.getBody());
    }

    @Test
    void getStageById_withNullId_shouldThrowBadRequestException() {
        when(stageService.getStageById(null)).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stage ID must not be null"));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> stageEndpoint.getStageById(null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Stage ID must not be null", exception.getReason());
    }

    @Test
    void getStageById_withNonExistentId_shouldThrowNotFoundException() {
        when(stageService.getStageById(999L)).thenThrow(new NotFoundException("Stage not found"));

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> stageEndpoint.getStageById(999L)
        );

        assertEquals("Stage not found", exception.getMessage());
    }

    @Test
    void getSectorsByStageId_withValidId_shouldReturnSectors() {
        when(sectorService.getSectorsOfStageId(1L)).thenReturn(sectorDtoList);

        ResponseEntity<List<SectorDto>> response = stageEndpoint.getSectorsOfStageId(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(sectorDtoList, response.getBody());
    }

    @Test
    void getSectorsByStageId_withNullId_shouldThrowBadRequestException() {
        when(sectorService.getSectorsOfStageId(null))
            .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stage ID must not be null"));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> stageEndpoint.getSectorsOfStageId(null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Stage ID must not be null", exception.getReason());
    }

    @Test
    void getSectorsByStageId_withNonExistentId_shouldThrowNotFoundException() {
        when(sectorService.getSectorsOfStageId(999L))
            .thenThrow(new NotFoundException("Could not find stage with id 999"));

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> stageEndpoint.getSectorsOfStageId(999L)
        );

        assertEquals("Could not find stage with id 999", exception.getMessage());
    }

    @Test
    void getStageWithSectorsAndSeats_withValidId_shouldReturnStageWithSectorsAndSeats() {
        Long stageId = 1L;
        StageWithSectorsAndSeatsDto mockDto = new StageWithSectorsAndSeatsDto();
        mockDto.setId(stageId);
        mockDto.setName("Stage 1");
        mockDto.setVenueId(2L);
        
        when(stageService.getStageWithSectorsAndSeats(stageId)).thenReturn(mockDto);
        
        ResponseEntity<StageWithSectorsAndSeatsDto> response = stageEndpoint.getStageWithSectorsAndSeats(stageId);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockDto, response.getBody());
        assertEquals(stageId, response.getBody().getId());
        assertEquals("Stage 1", response.getBody().getName());
        assertEquals(2L, response.getBody().getVenueId());
    }

    @Test
    void getStageWithSeatsStatusByPerformance_withValidId_shouldReturnStageWithSeatsStatus() {
        Long performanceId = 1L;
        StageWithSectorsAndSeatsStatusDto mockDto = new StageWithSectorsAndSeatsStatusDto();
        mockDto.setId(1L);
        mockDto.setName("Stage 1");
        
        // Create a sector with seats
        StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto sectorDto = 
            new StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto();
        sectorDto.setId(100L);
        sectorDto.setName("Test Sector");
        sectorDto.setPrice(25.0f);
        
        // Create a seat with status
        StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto seatDto = 
            new StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto();
        seatDto.setId(10L);
        seatDto.setRow(1);
        seatDto.setNumber(1);
        seatDto.setPerformanceId(performanceId);
        seatDto.setReservationStatus(ReservationStatus.BOUGHT);
        
        sectorDto.setSeats(List.of(seatDto));
        mockDto.setSectors(List.of(sectorDto));
        
        when(stageService.getStageWithSeatsStatusByPerformance(performanceId)).thenReturn(mockDto);
        
        ResponseEntity<StageWithSectorsAndSeatsStatusDto> response = 
            stageEndpoint.getStageWithSeatsStatusByPerformance(performanceId);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockDto, response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Stage 1", response.getBody().getName());
        
        // Verify sector data
        assertEquals(1, response.getBody().getSectors().size());
        StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto returnedSector = 
            response.getBody().getSectors().get(0);
        assertEquals(100L, returnedSector.getId());
        assertEquals("Test Sector", returnedSector.getName());
        assertEquals(25.0f, returnedSector.getPrice());
        
        // Verify seat data and reservation status
        assertEquals(1, returnedSector.getSeats().size());
        StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto returnedSeat = 
            returnedSector.getSeats().get(0);
        assertEquals(10L, returnedSeat.getId());
        assertEquals(1, returnedSeat.getRow());
        assertEquals(1, returnedSeat.getNumber());
        assertEquals(performanceId, returnedSeat.getPerformanceId());
        assertEquals(ReservationStatus.BOUGHT, returnedSeat.getReservationStatus());
    }
}
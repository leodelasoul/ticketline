package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageWithSectorsAndSeatsStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StageService;
import at.ac.tuwien.sepr.groupphase.backend.validators.UniqueStageRowColumnSectorValidator;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.validation.Validator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class StageServiceTest {

    @Mock
    private StageRepository stageRepository;

    @Mock
    private VenueRepository venueRepository;

    @Mock
    private Validator validator;

    @Mock
    private StageMapper stageMapper;

    @InjectMocks
    private StageService stageService;

    private Stage stage1;
    private Stage stage2;
    private StageDetailDto stageDetailDto1;
    private StageDetailDto stageDetailDto2;
    private List<Stage> stageList;
    private List<StageDetailDto> stageDetailDtoList;
    private Venue venue1;
    private Venue venue2;

    @BeforeEach
    void setUp() {
        venue1 = new Venue();
        venue1.setId(1L);
        venue1.setName("Venue 1");

        venue2 = new Venue();
        venue2.setId(2L);
        venue2.setName("Venue 2");

        stage1 = new Stage();
        stage1.setId(1L);
        stage1.setName("Stage 1");
        stage1.setVenue(venue1);

        stage2 = new Stage();
        stage2.setId(2L);
        stage2.setName("Stage 2");
        stage2.setVenue(venue2);

        stageList = Arrays.asList(stage1, stage2);

        stageDetailDto1 = new StageDetailDto();
        stageDetailDto1.setId(1L);
        stageDetailDto1.setName("Stage 1");
        stageDetailDto1.setVenueId(1L);

        stageDetailDto2 = new StageDetailDto();
        stageDetailDto2.setId(2L);
        stageDetailDto2.setName("Stage 2");
        stageDetailDto2.setVenueId(2L);

        stageDetailDtoList = Arrays.asList(stageDetailDto1, stageDetailDto2);
    }

    @Test
    void getStageById_withValidId_shouldReturnStageDto() throws NotFoundException {
        when(stageRepository.findStageById(1L)).thenReturn(stage1);
        when(stageMapper.stageToStageDto(stage1)).thenReturn(stageDetailDto1);

        StageDetailDto result = stageService.getStageById(1L);

        assertEquals(stageDetailDto1, result);
        assertEquals("Stage 1", result.getName());
        assertEquals(1L, result.getVenueId());
    }

    @Test
    void getStageById_withNonExistentId_shouldThrowNotFoundException() {
        when(stageRepository.findStageById(999L)).thenReturn(null);

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> stageService.getStageById(999L)
        );

        assertEquals("Could not find stage with id 999", exception.getMessage());
    }

    @Test
    void getAllStages_shouldReturnAllStageDtos() {
        when(stageRepository.findAll()).thenReturn(stageList);
        when(stageMapper.stageToStageDto(stageList)).thenReturn(stageDetailDtoList);

        List<StageDetailDto> result = stageService.getAllStages();

        assertEquals(2, result.size());
        assertThat(result).containsExactlyInAnyOrderElementsOf(stageDetailDtoList);
    }

    @Test
    void getAllStages_whenNoStagesExist_shouldReturnEmptyList() {
        when(stageRepository.findAll()).thenReturn(List.of());
        when(stageMapper.stageToStageDto(List.of())).thenReturn(List.of());

        List<StageDetailDto> result = stageService.getAllStages();

        assertThat(result).isEmpty();
    }

    @Test
    void getStagesByVenueId_withValidId_shouldReturnStageDtos() throws NotFoundException {
        when(venueRepository.existsById(1L)).thenReturn(true);
        when(stageRepository.findAllByVenueId(1L)).thenReturn(List.of(stage1));
        when(stageMapper.stageToStageDto(List.of(stage1))).thenReturn(List.of(stageDetailDto1));

        List<StageDetailDto> result = stageService.getStagesByVenueId(1L);

        assertEquals(1, result.size());
        assertEquals(stageDetailDto1, result.get(0));
    }

    @Test
    void getStagesByVenueId_withNonExistentId_shouldThrowNotFoundException() {
        when(venueRepository.existsById(999L)).thenReturn(false);

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> stageService.getStagesByVenueId(999L)
        );

        assertEquals("Could not find venue with id 999", exception.getMessage());
    }

    @Test
    void getStageWithSectorsAndSeats_withValidId_shouldReturnStageWithSectorsAndSeatsDto() {
        Long stageId = 3L;
        Stage stage = new Stage();
        stage.setId(stageId);
        stage.setName("Test Stage");
        
        List<Seat> seats = new ArrayList<>();
        Seat seat = new Seat();
        seat.setId(1L);
        seats.add(seat);
        stage.setSeats(seats);
        
        StageWithSectorsAndSeatsDto expectedDto = new StageWithSectorsAndSeatsDto();
        expectedDto.setId(stageId);
        expectedDto.setName("Test Stage");
        
        when(stageRepository.findStageWithSectorsAndSeatsById(stageId)).thenReturn(Optional.of(stage));
        when(stageMapper.stageToStageWithSectorsAndSeatsDto(stage)).thenReturn(expectedDto);
        
        StageWithSectorsAndSeatsDto result = stageService.getStageWithSectorsAndSeats(stageId);
        
        assertEquals(expectedDto, result);
        assertEquals(stageId, result.getId());
        assertEquals("Test Stage", result.getName());
    }

    @Test
    void getStageWithSectorsAndSeats_withNonExistentId_shouldThrowNotFoundException() {
        Long nonExistentStageId = 999L;
        when(stageRepository.findStageWithSectorsAndSeatsById(nonExistentStageId)).thenReturn(Optional.empty());
        
        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> stageService.getStageWithSectorsAndSeats(nonExistentStageId)
        );
        
        assertEquals("Could not find stage with ID 999", exception.getMessage());
    }

    @Test
    void getStageWithSeatsStatusByPerformance_shouldCorrectlyMapSeatReservationStatuses() {
        Long performanceId = 1L;
        
        Stage stage = new Stage();
        stage.setId(1L);
        stage.setName("Test Stage");
        
        Seat seat1 = new Seat();
        seat1.setId(10L);
        seat1.setRowNumber(1);
        seat1.setColumnNumber(1);
        seat1.setType(SeatType.SEATING);
        
        Sector sector = new Sector();
        sector.setId(100L);
        sector.setName("Test Sector");
        seat1.setSector(sector);
        
        Price price = new Price();
        price.setPerformance(new Performance());
        price.getPerformance().setId(performanceId);
        price.setPrice(25.0f);
        List<Price> prices = new ArrayList<>();
        prices.add(price);
        sector.setPrices(new java.util.HashSet<>(prices));
            
        Reservation reservation = new Reservation();
        reservation.setPerformance(new Performance());
        reservation.getPerformance().setId(performanceId);
        reservation.setStatus(ReservationStatus.BOUGHT);
        List<Reservation> reservations = new ArrayList<>();
        reservations.add(reservation);
        seat1.setReservations(new java.util.HashSet<>(reservations));

        
        List<Seat> seats = new ArrayList<>();
        seats.add(seat1);
        stage.setSeats(seats);
        
        when(stageRepository.findStageWithSeatsAndReservationsByPerformanceId(performanceId))
            .thenReturn(Optional.of(stage));
        
        StageWithSectorsAndSeatsStatusDto result = stageService.getStageWithSeatsStatusByPerformance(performanceId);
        
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Stage", result.getName());
        
        // Check sectors
        assertEquals(1, result.getSectors().size());
        StageWithSectorsAndSeatsStatusDto.SectorWithSeatsStatusDto sectorDto = result.getSectors().get(0);
        assertEquals(100L, sectorDto.getId());
        assertEquals("Test Sector", sectorDto.getName());
        assertEquals(25.0f, sectorDto.getPrice());
        
        // Check seats and reservation status
        assertEquals(1, sectorDto.getSeats().size());
        StageWithSectorsAndSeatsStatusDto.SeatWithStatusDto seatDto = sectorDto.getSeats().get(0);
        assertEquals(10L, seatDto.getId());
        assertEquals(1, seatDto.getRow());
        assertEquals(1, seatDto.getNumber());
        assertEquals(performanceId, seatDto.getPerformanceId());
        assertEquals(ReservationStatus.BOUGHT, seatDto.getReservationStatus());
    }

    @Test
    void twoSeatsWithSameRowAndNumber_shouldNotBeAllowedToBook() {
        
        List<SeatDto> invalidList1 = new ArrayList<>(); 

        SeatDto seatDto1 = new SeatDto();
        seatDto1.setRowNumber(1);
        seatDto1.setColumnNumber(1);
        seatDto1.setSectorId(1L);
        seatDto1.setType(SeatType.SEATING);
        invalidList1.add(seatDto1);

        SeatDto seatDto2 = new SeatDto();
        seatDto2.setRowNumber(1);
        seatDto2.setColumnNumber(1);
        seatDto2.setSectorId(1L);
        seatDto2.setType(SeatType.SEATING);
        invalidList1.add(seatDto2);

        
        // Create the validator
        SeatRepository seatRepository = mock(SeatRepository.class);
        UniqueStageRowColumnSectorValidator validator = new UniqueStageRowColumnSectorValidator(seatRepository);
    
        // Test the validator
        boolean isValid = validator.isValid(invalidList1, null);
        // Assert that validation fails because of duplicate seats
        assertFalse(isValid, "Validation should fail for duplicate seats");
        
        // Test with valid list (no duplicates)
        List<SeatDto> validList = new ArrayList<>();
        
        SeatDto validSeat1 = new SeatDto();
        validSeat1.setRowNumber(1);
        validSeat1.setColumnNumber(1);
        validSeat1.setSectorId(1L);
        validSeat1.setType(SeatType.SEATING);
        validList.add(validSeat1);
        
        SeatDto validSeat2 = new SeatDto();
        validSeat2.setRowNumber(1);
        validSeat2.setColumnNumber(2);
        validSeat2.setSectorId(1L);
        validSeat2.setType(SeatType.SEATING);
        validList.add(validSeat2);
        
        // Test the validator with valid list
        boolean isValidForValidList = validator.isValid(validList, null);
        
        // Assert that validation passes for non-duplicate seats
        assertTrue(isValidForValidList, "Validation should pass for non-duplicate seats");

    }
}
package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.IStageService;
import org.junit.jupiter.api.BeforeEach;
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

@ActiveProfiles({"test", "generateData"})
@ExtendWith(MockitoExtension.class)
class StageEndpointTest {

    @Mock
    private IStageService stageService;

    @InjectMocks
    private StageEndpoint stageEndpoint;

    private StageDto stageDto1;
    private StageDto stageDto2;
    private List<StageDto> stageDtoList;

    @BeforeEach
    void setUp() {
        stageDto1 = new StageDto();
        stageDto1.setId(1L);
        stageDto1.setName("Stage 1");
        stageDto1.setVenueId(2L);
        
        stageDto2 = new StageDto();
        stageDto2.setId(2L);
        stageDto2.setName("Stage 2");
        stageDto2.setVenueId(3L);
        
        stageDtoList = Arrays.asList(stageDto1, stageDto2);
    }

    @SuppressWarnings("null")
    @Test
    void getAllStages_shouldReturnAllStages() {
        when(stageService.getAllStages()).thenReturn(stageDtoList);

        ResponseEntity<List<StageDto>> response = stageEndpoint.getAllStages();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(stageDtoList, response.getBody());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void getStageById_withValidId_shouldReturnStage() {
        when(stageService.getStageById(1L)).thenReturn(stageDto1);

        ResponseEntity<StageDto> response = stageEndpoint.getStageById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(stageDto1, response.getBody());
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
    void testStageDtoToString() {
        StageDto stageDto = new StageDto();
        stageDto.setId(42L);
        stageDto.setName("Test Stage");
        stageDto.setVenueId(123L);
        
        String toStringResult = stageDto.toString();
        
        String expected = "StageDto{id=42, name='Test Stage', venueId=123}";
        assertEquals(expected, toStringResult);
    }
}
package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.StageEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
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

@Order(11)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles({"test"})
public class StageEndpointTest {

    @Mock
    private IStageService stageService;

    @InjectMocks
    private StageEndpoint stageEndpoint;

    private StageDetailDto stageDetailDto1;
    private StageDetailDto stageDetailDto2;
    private List<StageDetailDto> stageDetailDtoList;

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
}
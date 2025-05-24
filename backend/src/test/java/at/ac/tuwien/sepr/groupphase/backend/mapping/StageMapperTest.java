package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@ActiveProfiles({"test", "generateData"})
@ExtendWith(MockitoExtension.class)
class StageMapperTest {

    @InjectMocks
    private StageMapper stageMapper;

    @Test
    void stageToStageDto_withNullStage_shouldReturnNull() {
        StageDto result = stageMapper.stageToStageDto((Stage) null);
        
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
        
        StageDto result = stageMapper.stageToStageDto(stage);
        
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
        
        StageDto result = stageMapper.stageToStageDto(stage);
        
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Test Stage", result.getName());
        assertNull(result.getVenueId());
    }

    @Test
    void stageToStageDto_withNullStageList_shouldReturnNull() {
        List<StageDto> result = stageMapper.stageToStageDto((List<Stage>) null);
        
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
        
        List<StageDto> result = stageMapper.stageToStageDto(stages);
        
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
}
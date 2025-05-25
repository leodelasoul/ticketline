package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.StageMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.StageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test", "generateData"})
@ExtendWith(MockitoExtension.class)
class StageServiceTest {

    @Mock
    private StageRepository stageRepository;

    @Mock
    private VenueRepository venueRepository;
    
    @Mock
    private StageMapper stageMapper;

    @InjectMocks
    private StageService stageService;

    private Stage stage1;
    private Stage stage2;
    private StageDto stageDto1;
    private StageDto stageDto2;
    private List<Stage> stageList;
    private List<StageDto> stageDtoList;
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
        
        stageDto1 = new StageDto();
        stageDto1.setId(1L);
        stageDto1.setName("Stage 1");
        stageDto1.setVenueId(1L);
        
        stageDto2 = new StageDto();
        stageDto2.setId(2L);
        stageDto2.setName("Stage 2");
        stageDto2.setVenueId(2L);
        
        stageDtoList = Arrays.asList(stageDto1, stageDto2);
    }

    @Test
    void getStageById_withValidId_shouldReturnStageDto() throws NotFoundException {
        when(stageRepository.findStageById(1L)).thenReturn(stage1);
        when(stageMapper.stageToStageDto(stage1)).thenReturn(stageDto1);

        StageDto result = stageService.getStageById(1L);

        assertEquals(stageDto1, result);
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
        when(stageMapper.stageToStageDto(stageList)).thenReturn(stageDtoList);

        List<StageDto> result = stageService.getAllStages();

        assertEquals(2, result.size());
        assertThat(result).containsExactlyInAnyOrderElementsOf(stageDtoList);
    }

    @Test
    void getAllStages_whenNoStagesExist_shouldReturnEmptyList() {
        when(stageRepository.findAll()).thenReturn(List.of());
        when(stageMapper.stageToStageDto(List.of())).thenReturn(List.of());

        List<StageDto> result = stageService.getAllStages();

        assertThat(result).isEmpty();
    }
    
    @Test
    void getStagesByVenueId_withValidId_shouldReturnStageDtos() throws NotFoundException {
        when(venueRepository.existsById(1L)).thenReturn(true);
        when(stageRepository.findAllByVenueId(1L)).thenReturn(List.of(stage1));
        when(stageMapper.stageToStageDto(List.of(stage1))).thenReturn(List.of(stageDto1));

        List<StageDto> result = stageService.getStagesByVenueId(1L);

        assertEquals(1, result.size());
        assertEquals(stageDto1, result.get(0));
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
}
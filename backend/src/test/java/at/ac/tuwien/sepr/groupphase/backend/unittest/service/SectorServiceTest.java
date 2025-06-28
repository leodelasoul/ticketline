package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.SectorMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.SectorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class SectorServiceTest {

    @Mock
    private SectorRepository sectorRepository;

    @Mock
    private SectorMapper sectorMapper;

    private SectorService sectorService;

    @BeforeEach
    void setUp() {
        sectorService = new SectorService(sectorRepository, sectorMapper);
    }

    @Test
    void getSectorsOfStageId_withValidId_shouldReturnSectors() {
        Long stageId = 1L;
        
        Sector sector1 = new Sector();
        sector1.setId(1L);
        sector1.setName("Sector 1");
        
        Sector sector2 = new Sector();
        sector2.setId(2L);
        sector2.setName("Sector 2");
        
        List<Sector> sectors = Arrays.asList(sector1, sector2);
        
        SectorDto sectorDto1 = new SectorDto();
        sectorDto1.setId(1L);
        sectorDto1.setName("Sector 1");
        
        SectorDto sectorDto2 = new SectorDto();
        sectorDto2.setId(2L);
        sectorDto2.setName("Sector 2");
        
        List<SectorDto> expectedSectorDtos = Arrays.asList(sectorDto1, sectorDto2);
        
        when(sectorRepository.findByStageId(stageId)).thenReturn(sectors);
        when(sectorMapper.sectorToSectorDto(sectors)).thenReturn(expectedSectorDtos);
        
        List<SectorDto> actualSectorDtos = sectorService.getSectorsOfStageId(stageId);
        
        assertNotNull(actualSectorDtos);
        assertEquals(expectedSectorDtos, actualSectorDtos);
        assertEquals(2, actualSectorDtos.size());
        verify(sectorRepository, times(1)).findByStageId(stageId);
        verify(sectorMapper, times(1)).sectorToSectorDto(sectors);
    }

    @Test
    void getSectorsOfStageId_withEmptyResult_shouldReturnEmptyList() {
        Long stageId = 1L;
        List<Sector> emptySectors = List.of();
        List<SectorDto> emptySectorDtos = List.of();
        
        when(sectorRepository.findByStageId(stageId)).thenReturn(emptySectors);
        when(sectorMapper.sectorToSectorDto(emptySectors)).thenReturn(emptySectorDtos);
        
        List<SectorDto> result = sectorService.getSectorsOfStageId(stageId);
        
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(sectorRepository, times(1)).findByStageId(stageId);
        verify(sectorMapper, times(1)).sectorToSectorDto(emptySectors);
    }

    @Test
    void getSectorsOfStageId_withNullResult_shouldThrowNotFoundException() {
        Long stageId = 999L;
        when(sectorRepository.findByStageId(stageId)).thenReturn(null);
        
        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> sectorService.getSectorsOfStageId(stageId)
        );
        
        assertEquals(String.format("Could not find stage with id %d", stageId), exception.getMessage());
        verify(sectorRepository, times(1)).findByStageId(stageId);
    }
}
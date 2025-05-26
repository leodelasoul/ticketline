package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.StageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.PerformanceService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class PerformanceServiceTest {

    @Mock
    private PerformanceRepository performanceRepository;

    @Mock
    private PerformanceMapper performanceMapper;

    @InjectMocks
    private PerformanceService performanceService;

    private List<Performance> testPerformances;
    private List<Performance> testPerformancesWithPrices;
    private List<PerformanceDetailDto> testPerformanceDetailDtos;
    private Event testEvent;

    @BeforeEach
    void setUp() {
        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Test Event");
        
        Artist artist = new Artist();
        artist.setId(1L);
        artist.setName("Test Artist");
        
        Stage stage = new Stage();
        stage.setId(1L);
        stage.setName("Test Stage");
        
        testPerformances = new ArrayList<>();
        testPerformancesWithPrices = new ArrayList<>();
        testPerformanceDetailDtos = new ArrayList<>();

        Sector sector = new Sector();
        sector.setId(1L);
        sector.setName("Test Sector");
        
        for (long i = 1; i <= 2; i++) {
            Performance performance = new Performance();
            performance.setId(i);
            performance.setEvent(testEvent);
            performance.setArtist(artist);
            performance.setStage(stage);
            performance.setStartTime(LocalDateTime.now().plusDays(i));
            performance.setDuration((int) i);
            performance.setGenre("Test Genre " + i);
            testPerformances.add(performance);
            
            Performance performanceWithPrices = new Performance();
            performanceWithPrices.setId(i);
            performanceWithPrices.setEvent(testEvent);
            performanceWithPrices.setArtist(artist);
            performanceWithPrices.setStage(stage);
            performanceWithPrices.setStartTime(LocalDateTime.now().plusDays(i));
            performanceWithPrices.setDuration((int) i);
            performanceWithPrices.setGenre("Test Genre " + i);
            
            List<Price> prices = new ArrayList<>();
            Price price = Price.builder()
                .price((float)(10.0 * i))
                .sector(sector)
                .performance(performanceWithPrices)
                .build();
            prices.add(price);
            performanceWithPrices.setPrices(prices);
            
            testPerformancesWithPrices.add(performanceWithPrices);
            
            PerformanceDetailDto dto = new PerformanceDetailDto();
            dto.setId(i);
            dto.setEventId(testEvent.getId());
            
            PerformanceDetailDto.ArtistMinimalDto artistDto = new PerformanceDetailDto.ArtistMinimalDto();
            artistDto.setId(artist.getId());
            artistDto.setName(artist.getName());
            dto.setArtist(artistDto);
            
            StageDto stageDto = new StageDto();
            stageDto.setId(stage.getId());
            stageDto.setName(stage.getName());
            dto.setStage(stageDto);
            
            testPerformanceDetailDtos.add(dto);
        }
    }

    @Test
    void getImageById_withValidImage_shouldReturnImageDto() {
        byte[] image = new byte[] {1, 2, 3};
        Performance performance = new Performance();
        performance.setId(1L);
        performance.setImage(image);
        performance.setMimeType("image/png");

        ImageDto dto = new ImageDto(image, "image/png");

        when(performanceRepository.findPerformanceById(1L)).thenReturn(performance);
        when(performanceMapper.toImageDto(performance)).thenReturn(dto);

        ImageDto result = performanceService.getImageById(1L);

        assertEquals(dto, result);
    }

    @Test
    void getImageById_withInvalidId_shouldThrowNotFoundException() {
        when(performanceRepository.findPerformanceById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> performanceService.getImageById(999L));
    }

    @Test
    void getImageById_withNoImage_shouldThrowNotFoundException() {
        Performance performance = new Performance();
        performance.setId(1L);
        performance.setImage(null);

        when(performanceRepository.findPerformanceById(1L)).thenReturn(performance);

        assertThrows(NotFoundException.class, () -> performanceService.getImageById(1L));
    }

    @Test
    void getImageById_withInvalidMimeType_shouldThrowValidationException() {
        Performance performance = new Performance();
        performance.setId(1L);
        performance.setImage(new byte[] {1});
        performance.setMimeType("invalid/type@");

        when(performanceRepository.findPerformanceById(1L)).thenReturn(performance);

        assertThrows(IllegalArgumentException.class, () -> performanceService.getImageById(1L));
    }

    @Test
    void getImageById_withNullMimeType_shouldThrowValidationException() {
        Performance performance = new Performance();
        performance.setId(1L);
        performance.setImage(new byte[] {1});
        performance.setMimeType(null);

        when(performanceRepository.findPerformanceById(1L)).thenReturn(performance);

        assertThrows(IllegalArgumentException.class, () -> performanceService.getImageById(1L));
    }

    @Test
    void getPerformancesByEventId_withPerformances_returnsPerformanceDetailDtos() {
        Long eventId = 1L;
        List<Long> performanceIds = List.of(1L, 2L);
        
        when(performanceRepository.findByEventId(eventId)).thenReturn(testPerformances);
        when(performanceRepository.fetchPerformancesWithPrices(performanceIds)).thenReturn(testPerformancesWithPrices);
        
        for (int i = 0; i < testPerformancesWithPrices.size(); i++) {
            when(performanceMapper.toDetailDto(testPerformancesWithPrices.get(i))).thenReturn(testPerformanceDetailDtos.get(i));
        }

        List<PerformanceDetailDto> result = performanceService.getPerformancesByEventId(eventId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());
        
        verify(performanceRepository, times(1)).findByEventId(eventId);
        verify(performanceRepository, times(1)).fetchPerformancesWithPrices(performanceIds);
        verify(performanceMapper, times(2)).toDetailDto(any(Performance.class));
    }

    @Test
    void getPerformancesByEventId_withNoPerformances_returnsEmptyList() {
        Long eventId = 999L;
        when(performanceRepository.findByEventId(eventId)).thenReturn(Collections.emptyList());

        List<PerformanceDetailDto> result = performanceService.getPerformancesByEventId(eventId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(performanceRepository, times(1)).findByEventId(eventId);
        verify(performanceRepository, never()).fetchPerformancesWithPrices(anyList());
        verify(performanceMapper, never()).toDetailDto(any(Performance.class));
    }

}

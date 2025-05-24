package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.PerformanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@Disabled
@ExtendWith(MockitoExtension.class)
class PerformanceServiceTest {

    @Mock
    private PerformanceRepository performanceRepository;

    @Mock
    private PerformanceMapper performanceMapper;

    @InjectMocks
    private PerformanceService performanceService;

    private Performance performance1;
    private Performance performance2;
    private PerformanceDetailDto performanceDetailDto1;
    private PerformanceDetailDto performanceDetailDto2;
    private byte[] imageData;

    @BeforeEach
    void setUp() {
        imageData = "test image data".getBytes();
        LocalDateTime now = LocalDateTime.now();
        
        performance1 = createPerformance(1L, now.plusDays(1), now.plusDays(1).plusHours(2), imageData);
        performance2 = createPerformance(2L, now.plusDays(2), now.plusDays(2).plusHours(2), null);
        
        performanceDetailDto1 = new PerformanceDetailDto();
        performanceDetailDto1.setId(1L);
        
        performanceDetailDto2 = new PerformanceDetailDto();
        performanceDetailDto2.setId(2L);
    }
    
    private Performance createPerformance(Long id, LocalDateTime startTime, LocalDateTime endTime, byte[] image) {
        Performance performance = new Performance();
        performance.setId(id);
        
        try {
            java.lang.reflect.Field startTimeField = Performance.class.getDeclaredField("startTime");
            startTimeField.setAccessible(true);
            startTimeField.set(performance, startTime);
            
            java.lang.reflect.Field endTimeField = Performance.class.getDeclaredField("endTime");
            endTimeField.setAccessible(true);
            endTimeField.set(performance, endTime);
            
            if (image != null) {
                java.lang.reflect.Field imageField = Performance.class.getDeclaredField("image");
                imageField.setAccessible(true);
                imageField.set(performance, image);
            }
            
            if (id == 1L) {
                Set<Price> prices = new HashSet<>();
                Price price = new Price();
                java.lang.reflect.Field amountField = Price.class.getDeclaredField("amount");
                amountField.setAccessible(true);
                amountField.set(price, 50.0);
                prices.add(price);
                
                java.lang.reflect.Field pricesField = Performance.class.getDeclaredField("prices");
                pricesField.setAccessible(true);
                pricesField.set(performance, prices);
            } else if (id == 2L) {
                Set<Price> prices = new HashSet<>();
                Price price = new Price();
                java.lang.reflect.Field amountField = Price.class.getDeclaredField("amount");
                amountField.setAccessible(true);
                amountField.set(price, 75.0);
                prices.add(price);
                
                java.lang.reflect.Field pricesField = Performance.class.getDeclaredField("prices");
                pricesField.setAccessible(true);
                pricesField.set(performance, prices);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Performance object", e);
        }
        
        return performance;
    }

    @Test
    void getImageById_shouldReturnImageDto() {
        ImageDto expectedImageDto = new ImageDto(imageData, "image/jpeg");
        
        when(performanceRepository.findPerformanceById(1L)).thenReturn(performance1);
        when(performanceMapper.toImageDto(performance1)).thenReturn(expectedImageDto);

        ImageDto result = performanceService.getImageById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getImage()).isEqualTo(imageData);
        verify(performanceRepository, times(1)).findPerformanceById(1L);
        verify(performanceMapper, times(1)).toImageDto(performance1);
    }

    @Test
    void getPerformancesByEventId_withPerformances_shouldReturnList() {
        Long eventId = 1L;
        List<Performance> basicPerformances = Arrays.asList(performance1, performance2);
        List<Long> performanceIds = Arrays.asList(1L, 2L);
        List<Performance> performancesWithPrices = Arrays.asList(performance1, performance2);
        
        when(performanceRepository.findByEventId(eventId)).thenReturn(basicPerformances);
        when(performanceRepository.fetchPerformancesWithPrices(performanceIds)).thenReturn(performancesWithPrices);
        when(performanceMapper.toDetailDto(performance1)).thenReturn(performanceDetailDto1);
        when(performanceMapper.toDetailDto(performance2)).thenReturn(performanceDetailDto2);

        List<PerformanceDetailDto> result = performanceService.getPerformancesByEventId(eventId);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(performanceDetailDto1, performanceDetailDto2);
        verify(performanceRepository, times(1)).findByEventId(eventId);
        verify(performanceRepository, times(1)).fetchPerformancesWithPrices(performanceIds);
        verify(performanceMapper, times(1)).toDetailDto(performance1);
        verify(performanceMapper, times(1)).toDetailDto(performance2);
    }

    @Test
    void getPerformancesByEventId_withNoPerformances_shouldReturnEmptyList() {
        Long eventId = 1L;
        when(performanceRepository.findByEventId(eventId)).thenReturn(Collections.emptyList());

        List<PerformanceDetailDto> result = performanceService.getPerformancesByEventId(eventId);

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(performanceRepository, times(1)).findByEventId(eventId);
        verify(performanceRepository, times(0)).fetchPerformancesWithPrices(Collections.emptyList());
    }
}
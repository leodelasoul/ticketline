package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.PerformanceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class PerformanceServiceTest {

    @Mock
    private PerformanceRepository performanceRepository;

    @Mock
    private PerformanceMapper performanceMapper;

    @InjectMocks
    private PerformanceService performanceService;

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

}

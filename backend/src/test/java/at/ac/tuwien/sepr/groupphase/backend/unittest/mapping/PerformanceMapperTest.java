package at.ac.tuwien.sepr.groupphase.backend.unittest.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PriceMinimalDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PerformanceMapperTest {

    private PerformanceMapper performanceMapper;
    private Performance testPerformance;
    private byte[] testImage;
    private String testMimeType;

    @BeforeEach
    void setUp() {
        performanceMapper = new PerformanceMapper();

        testImage = "test image data".getBytes();
        testMimeType = "image/png";

        Artist artist = new Artist();
        artist.setId(1L);
        artist.setName("Test Artist");

        Event event = new Event();
        event.setId(2L);
        event.setName("Test Event");

        Stage stage = new Stage();
        stage.setId(3L);
        stage.setName("Test Stage");

        Sector sector1 = new Sector();
        sector1.setId(4L);
        sector1.setName("VIP");

        Sector sector2 = new Sector();
        sector2.setId(5L);
        sector2.setName("Standard");

        testPerformance = new Performance();
        testPerformance.setId(10L);
        testPerformance.setArtist(artist);
        testPerformance.setEvent(event);
        testPerformance.setStage(stage);
        testPerformance.setStartTime(LocalDateTime.of(2023, 6, 15, 19, 30));
        testPerformance.setDuration(120);
        testPerformance.setGenre("Rock");
        testPerformance.setImage(testImage);
        testPerformance.setMimeType(testMimeType);

        List<Price> prices = new ArrayList<>();

        Price price1 = Price.builder()
            .price(150.0f)
            .sector(sector1)
            .performance(testPerformance)
            .build();

        Price price2 = Price.builder()
            .price(80.0f)
            .sector(sector2)
            .performance(testPerformance)
            .build();

        prices.add(price1);
        prices.add(price2);

        testPerformance.setPrices(prices);
    }

    @Test
    void toImageDto_withValidPerformance_returnsCorrectImageDto() {
        ImageDto result = performanceMapper.toImageDto(testPerformance);

        assertNotNull(result);
        assertArrayEquals(testImage, result.getImage());
        assertEquals(testMimeType, result.getMimeType());
    }

    @Test
    void toImageDto_withNullPerformance_returnsNull() {
        ImageDto result = performanceMapper.toImageDto(null);

        assertNull(result);
    }

    @Test
    void toMinimalDto_withValidPerformance_returnsCorrectMinimalDto() {
        PerformanceMinimalDto result = performanceMapper.toMinimalDto(testPerformance);

        assertNotNull(result);
        assertEquals(3L, result.getStageId());
        assertEquals(2L, result.getEventId());
    }

    @Test
    void toMinimalDto_withNullPerformance_returnsNull() {
        PerformanceMinimalDto result = performanceMapper.toMinimalDto(null);

        assertNull(result);
    }

    @Test
    void toDetailDto_withValidPerformance_returnsCorrectDetailDto() {
        PerformanceDetailDto result = performanceMapper.toDetailDto(testPerformance);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(LocalDateTime.of(2023, 6, 15, 19, 30), result.getStartTime());
        assertEquals(120, result.getDuration());
        assertEquals("Rock", result.getGenre());
        assertEquals(2L, result.getEventId());

        assertNotNull(result.getArtist());
        assertEquals(1L, result.getArtist().getId());
        assertEquals("Test Artist", result.getArtist().getName());

        assertNotNull(result.getStage());
        assertEquals(3L, result.getStage().getId());
        assertEquals("Test Stage", result.getStage().getName());

        assertNotNull(result.getPrices());
        assertEquals(2, result.getPrices().size());

        // prices sorted by id
        List<PriceMinimalDto> sortedPrices = new ArrayList<>(result.getPrices());
        sortedPrices.sort((p1, p2) -> p1.getId().compareTo(p2.getId()));

        assertEquals(4L, sortedPrices.get(0).getId());
        assertEquals(150.0f, sortedPrices.get(0).getPrice());
        assertEquals("VIP", sortedPrices.get(0).getSector());

        assertEquals(5L, sortedPrices.get(1).getId());
        assertEquals(80.0f, sortedPrices.get(1).getPrice());
        assertEquals("Standard", sortedPrices.get(1).getSector());
    }

    @Test
    void toDetailDto_withNullPerformance_returnsNull() {
        PerformanceDetailDto result = performanceMapper.toDetailDto(null);

        assertNull(result);
    }
}
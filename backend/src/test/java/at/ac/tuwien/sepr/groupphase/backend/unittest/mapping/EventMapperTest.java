package at.ac.tuwien.sepr.groupphase.backend.unittest.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventMapperTest {

    private EventMapper eventMapper;
    private Event testEvent;
    private byte[] testImage;
    private String testMimeType;

    @BeforeEach
    void setUp() {
        eventMapper = new EventMapper();

        testImage = "test image data".getBytes();
        testMimeType = "image/png";

        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Venue");
        venue.setStreet("Test Street 123");
        venue.setCity("Vienna");
        venue.setCountry("Austria");
        venue.setZipCode("1010");

        testEvent = new Event();
        testEvent.setId(1L);
        testEvent.setName("Test Event");
        testEvent.setDescription("Test Description");
        testEvent.setType(EventType.CONCERT);
        testEvent.setImage(testImage);
        testEvent.setMimeType(testMimeType);
        testEvent.setVenue(venue);

        List<Performance> performances = new ArrayList<>();

        Performance performance1 = new Performance();
        performance1.setId(1L);
        performance1.setStartTime(LocalDateTime.of(2023, 6, 15, 19, 30));

        List<Price> prices1 = new ArrayList<>();

        Sector sector1 = new Sector();
        sector1.setId(1L);
        sector1.setName("VIP");

        Price price1 = Price.builder()
            .price(150.0f)
            .sector(sector1)
            .performance(performance1)
            .build();

        prices1.add(price1);
        performance1.setPrices(prices1);

        // Performance 2 (later date)
        Performance performance2 = new Performance();
        performance2.setId(2L);
        performance2.setStartTime(LocalDateTime.of(2023, 6, 20, 20, 0));

        List<Price> prices2 = new ArrayList<>();

        Sector sector2 = new Sector();
        sector2.setId(2L);
        sector2.setName("Standard");

        Price price2 = Price.builder()
            .price(80.0f)
            .sector(sector2)
            .performance(performance2)
            .build();

        prices2.add(price2);
        performance2.setPrices(prices2);

        performances.add(performance1);
        performances.add(performance2);

        testEvent.setPerformances(performances);
    }

    @Test
    void toImageDto_withValidEvent_returnsCorrectImageDto() {
        ImageDto result = eventMapper.toImageDto(testEvent);

        assertNotNull(result);
        assertArrayEquals(testImage, result.getImage());
        assertEquals(testMimeType, result.getMimeType());
    }

    @Test
    void toDetailDto_withNullEvent_returnsNull() {
        EventDetailDto result = eventMapper.toDetailDto(null);

        assertNull(result);
    }

    @Test
    void toDetailDto_withValidEvent_returnsCorrectEventDetailDto() {
        EventDetailDto result = eventMapper.toDetailDto(testEvent);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Event", result.getName());
        assertEquals("Test Description", result.getDescription());
        assertEquals(EventType.CONCERT, result.getType());

        assertEquals(80.0f, result.getLowestPrice());
        assertEquals(LocalDateTime.of(2023, 6, 15, 19, 30), result.getFirstPerformanceDate());
        assertEquals(LocalDateTime.of(2023, 6, 20, 20, 0), result.getLastPerformanceDate());
        assertEquals(2L, result.getNumberOfPerformances());

        assertNotNull(result.getVenue());
        assertEquals(1L, result.getVenue().getId());
        assertEquals("Test Venue", result.getVenue().getName());
        assertEquals("Test Street 123", result.getVenue().getStreet());
        assertEquals("Vienna", result.getVenue().getCity());
        assertEquals("Austria", result.getVenue().getCountry());
        assertEquals("1010", result.getVenue().getZipCode());
    }

    @Test
    void toDetailDto_withEventWithoutPerformances_returnsEventDetailDtoWithNullCalculatedFields() {
        testEvent.setPerformances(Collections.emptyList());

        EventDetailDto result = eventMapper.toDetailDto(testEvent);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Event", result.getName());
        assertEquals("Test Description", result.getDescription());

        assertNull(result.getLowestPrice());
        assertNull(result.getFirstPerformanceDate());
        assertNull(result.getLastPerformanceDate());
        assertEquals(0L, result.getNumberOfPerformances());
    }

    @Test
    void toDetailDto_withEventWithoutVenue_returnsEventDetailDtoWithNullVenue() {
        testEvent.setVenue(null);

        EventDetailDto result = eventMapper.toDetailDto(testEvent);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Event", result.getName());
        assertEquals("Test Description", result.getDescription());

        assertNull(result.getVenue());
    }

    @Test
    void toDetailDto_withEventWithPerformancesWithoutPrices_returnsEventDetailDtoWithNullLowestPrice() {
        for (Performance performance : testEvent.getPerformances()) {
            performance.setPrices(Collections.emptyList());
        }

        EventDetailDto result = eventMapper.toDetailDto(testEvent);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        assertNull(result.getLowestPrice());

        assertEquals(LocalDateTime.of(2023, 6, 15, 19, 30), result.getFirstPerformanceDate());
        assertEquals(LocalDateTime.of(2023, 6, 20, 20, 0), result.getLastPerformanceDate());
        assertEquals(2L, result.getNumberOfPerformances());
    }

    @Test
    void toDetailDto_withEventWithPerformancesWithoutStartTimes_returnsEventDetailDtoWithNullDates() {
        for (Performance performance : testEvent.getPerformances()) {
            performance.setStartTime(null);
        }

        EventDetailDto result = eventMapper.toDetailDto(testEvent);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        assertNull(result.getFirstPerformanceDate());
        assertNull(result.getLastPerformanceDate());

        assertEquals(80.0f, result.getLowestPrice());
        assertEquals(2L, result.getNumberOfPerformances());
    }

    @Test
    void toEventListDto_withNullEvent_returnsNull() {
        assertNull(EventMapper.toEventListDto(null));
    }

    @Test
    void toEventListDto_withPerformances_mapsAllFields() {
        EventListDto dto = EventMapper.toEventListDto(testEvent);
        assertNotNull(dto);
        assertEquals(testEvent.getName(), dto.getName());
        assertEquals(testEvent.getPerformances().size(), dto.getNumberOfPerformances());
        assertTrue(dto.getLowestPrice() > 0);
    }
}
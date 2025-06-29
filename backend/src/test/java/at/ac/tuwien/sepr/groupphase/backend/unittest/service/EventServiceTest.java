package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.*;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    private final Event testEvent = new Event();
    @Mock
    private EventRepository eventRepository;
    @Mock
    private PriceRepository priceRepository;
    @Mock
    private EventMapper eventMapper;
    @InjectMocks
    private EventService eventService;
    private EventDetailDto testEventDetailDto = new EventDetailDto();

    @BeforeEach
    void setUp() {
        testEvent.setId(1L);
        testEvent.setName("Test Event");
        testEvent.setDescription("Test Description");

        Venue venue = new Venue();
        venue.setId(2L);
        venue.setName("Test Venue");
        testEvent.setVenue(venue);

        testEventDetailDto = new EventDetailDto();
        testEventDetailDto.setId(1L);
        testEventDetailDto.setName("Test Event");
        testEventDetailDto.setDescription("Test Description");
    }

    @Test
    void getImageById_withValidImage_shouldReturnImageDto() {
        byte[] image = new byte[] {1, 2, 3};
        Event event = new Event();
        event.setId(1L);
        event.setImage(image);
        event.setMimeType("image/png");

        ImageDto dto = new ImageDto(image, "image/png");

        when(eventRepository.findEventById(1L)).thenReturn(event);
        when(eventMapper.toImageDto(event)).thenReturn(dto);

        ImageDto result = eventService.getImageById(1L);

        assertEquals(dto, result);
    }

    @Test
    void getImageById_withInvalidId_shouldThrowNotFoundException() {
        when(eventRepository.findEventById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> eventService.getImageById(999L));
    }

    @Test
    void getImageById_withNoImage_shouldThrowNotFoundException() {
        Event event = new Event();
        event.setId(1L);
        event.setImage(null);

        when(eventRepository.findEventById(1L)).thenReturn(event);

        assertThrows(NotFoundException.class, () -> eventService.getImageById(1L));
    }

    @Test
    void getImageById_withInvalidMimeType_shouldThrowValidationException() {
        Event event = new Event();
        event.setId(1L);
        event.setImage(new byte[] {1});
        event.setMimeType("invalid/type@");

        when(eventRepository.findEventById(1L)).thenReturn(event);

        assertThrows(IllegalArgumentException.class, () -> eventService.getImageById(1L));
    }

    @Test
    void getImageById_withNullMimeType_shouldThrowValidationException() {
        Event event = new Event();
        event.setId(1L);
        event.setImage(new byte[] {1});
        event.setMimeType(null);

        when(eventRepository.findEventById(1L)).thenReturn(event);

        assertThrows(IllegalArgumentException.class, () -> eventService.getImageById(1L));
    }

    @Test
    void search_withValidPageable_shouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        EventSearchDto searchDto = new EventSearchDto();
        Page<EventListDto> expectedPage = new PageImpl<>(List.of());

        when(eventRepository.searchEventsPage(
            any(), any(), any(), any(), any(), any(), any(), eq(pageable)
        )).thenReturn(expectedPage);

        Page<EventListDto> result = eventService.search(searchDto, pageable);
        assertEquals(expectedPage, result);
    }

    @Test
    void unsuccessfulSearch_shouldReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        EventSearchDto searchDto = new EventSearchDto();
        Page<EventListDto> expectedPage = new PageImpl<>(List.of(), pageable, 0);

        when(eventRepository.searchEventsPage(
            any(), any(), any(), any(), any(), any(), any(), eq(pageable)
        )).thenReturn(expectedPage);

        Page<EventListDto> result = eventService.search(searchDto, pageable);
        assertEquals(expectedPage, result);
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void successfulSearch_shouldReturnPageWithEventListDto() {
        Pageable pageable = PageRequest.of(0, 10);
        EventSearchDto searchDto = new EventSearchDto();
        searchDto.setSearchTerm("concert");
        searchDto.setType(EventType.CONCERT);
        searchDto.setDateAfter(LocalDate.of(2025, 5, 1));
        searchDto.setDateBefore(LocalDate.of(2025, 5, 31));
        searchDto.setPriceLowerThan(100.0);
        searchDto.setPriceHigherThan(50.0);
        searchDto.setOnlyUpcoming(true);

        EventListDto dto1 = new EventListDto();
        EventListDto dto2 = new EventListDto();
        List<EventListDto> content = List.of(dto1, dto2);
        Page<EventListDto> expectedPage = new PageImpl<>(content, pageable, 2);

        when(eventRepository.searchEventsPage(
            eq("concert"),
            eq(EventType.CONCERT),
            any(),
            any(),
            eq(100.0),
            eq(50.0),
            eq(true),
            eq(pageable)
        )).thenReturn(expectedPage);

        Page<EventListDto> result = eventService.search(searchDto, pageable);

        assertEquals(expectedPage, result);
        assertEquals(2, result.getTotalElements());
    }


    @Test
    void search_withInvalidPageSize_shouldThrowPaginationException() {
        Pageable pageable = PageRequest.of(0, 101);
        EventSearchDto searchDto = new EventSearchDto();
        assertThrows(PaginationException.class, () -> eventService.search(searchDto, pageable));
    }

    @Test
    void getTopTenEvents_shouldReturnTopTenEvents() {
        List<TopEventDto> expected = List.of(new TopEventDto(), new TopEventDto());

        when(eventRepository.findTopTenBestSellingEventsByMonth(
            eq(EventType.CONCERT),
            any(),
            any(),
            eq(PageRequest.of(0, 10))
        )).thenReturn(expected);

        List<TopEventDto> result = eventService.getTopTenEvents("May", EventType.CONCERT);
        assertEquals(expected, result);
    }

    @Test
    void getTopTenEvents_withLowercaseMonth_shouldWork() {
        when(eventRepository.findTopTenBestSellingEventsByMonth(any(), any(), any(), any()))
            .thenReturn(List.of(new TopEventDto()));

        List<TopEventDto> result = eventService.getTopTenEvents("may", EventType.MOVIE);
        assertEquals(1, result.size());
    }


    @Test
    void getTopTenEvents_withNullEventType_shouldReturnTopTenEvents() {
        List<TopEventDto> expected = List.of(new TopEventDto(), new TopEventDto());

        when(eventRepository.findTopTenBestSellingEventsByMonth(
            eq(null),
            any(),
            any(),
            eq(PageRequest.of(0, 10))
        )).thenReturn(expected);

        List<TopEventDto> result = eventService.getTopTenEvents("May", null);
        assertEquals(expected, result);
    }


    @Test
    void unsuccesfulGetTopTenEvents_shouldReturnEmptyPage() {
        when(eventRepository.findTopTenBestSellingEventsByMonth(
            eq(EventType.CONCERT),
            any(),
            any(),
            eq(PageRequest.of(0, 10))
        )).thenReturn(List.of());

        List<TopEventDto> result = eventService.getTopTenEvents("May", EventType.CONCERT);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void GetTopTenEvents_with_invalidMonth_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> eventService.getTopTenEvents("invalid", EventType.CONCERT));
    }

    @Test
    void getEventById_withValidId_returnsEventDetailDto() {
        Long eventId = 1L;
        when(eventRepository.findEventById(eventId)).thenReturn(testEvent);
        when(eventMapper.toDetailDto(testEvent)).thenReturn(testEventDetailDto);

        EventDetailDto result = eventService.getEventById(eventId);

        assertNotNull(result);
        assertEquals(testEventDetailDto.getId(), result.getId());
        assertEquals(testEventDetailDto.getName(), result.getName());
        assertEquals(testEventDetailDto.getDescription(), result.getDescription());

        verify(eventRepository, times(1)).findEventById(eventId);
        verify(eventMapper, times(1)).toDetailDto(testEvent);
    }

    @Test
    void getEventById_withNonExistentId_throwsNotFoundException() {
        Long nonExistentId = 999L;
        when(eventRepository.findEventById(nonExistentId)).thenReturn(null);

        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> eventService.getEventById(nonExistentId));

        assertEquals("Event with ID " + nonExistentId + " not found", exception.getMessage());
        verify(eventRepository, times(1)).findEventById(nonExistentId);
        verify(eventMapper, never()).toDetailDto(any());
    }

    @Test
    void filterEvents_withPaginationLimits_throwsOnBadPageSize() {
        Pageable badPage = PageRequest.of(0, 101);
        assertThrows(PaginationException.class,
            () -> eventService.filterEvents("any", 10.0, 50.0, badPage));
    }

    @Test
    void getPriceRange_withValidRepositoryData_returnsDto() {
        when(priceRepository.findGlobalMinMaxPrices()).thenReturn(List.of(5.0f, 500.0f));
        PriceRangeDto range = eventService.getPriceRange();
        assertEquals(5.0, range.getMin());
        assertEquals(500.0, range.getMax());
    }

}

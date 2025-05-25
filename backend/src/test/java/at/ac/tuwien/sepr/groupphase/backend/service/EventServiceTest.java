package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventMapper eventMapper;

    @InjectMocks
    private EventService eventService;

    private Event testEvent;
    private EventDetailDto testEventDetailDto;

    @BeforeEach
    void setUp() {
        testEvent = new Event();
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
}
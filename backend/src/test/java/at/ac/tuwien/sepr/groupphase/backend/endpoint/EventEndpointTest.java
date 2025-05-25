package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.EventService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventEndpointTest {

    @Mock
    private IPerformanceService performanceService;

    @Mock
    private EventService eventService;

    @InjectMocks
    private EventEndpoint eventEndpoint;

    private List<PerformanceDetailDto> mockPerformances;

    @BeforeEach
    void setUp() {
        mockPerformances = new ArrayList<>();
        
        PerformanceDetailDto performance1 = new PerformanceDetailDto();
        performance1.setId(1L);
        performance1.setGenre("Rock");
        performance1.setDuration(120);
        performance1.setStartTime(LocalDateTime.now().plusDays(1));
        
        PerformanceDetailDto performance2 = new PerformanceDetailDto();
        performance2.setId(2L);
        performance2.setGenre("Jazz");
        performance2.setDuration(90);
        performance2.setStartTime(LocalDateTime.now().plusDays(2));
        
        mockPerformances.add(performance1);
        mockPerformances.add(performance2);
    }

    @Test
    void getPerformancesOfEvent_withValidId_returnsPerformances() {
        Long eventId = 1L;
        when(performanceService.getPerformancesByEventId(eventId)).thenReturn(mockPerformances);

        ResponseEntity<List<PerformanceDetailDto>> response = eventEndpoint.getPerformancesOfEvent(eventId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());
        assertEquals(2L, response.getBody().get(1).getId());
        verify(performanceService, times(1)).getPerformancesByEventId(eventId);
    }

    @Test
    void getPerformancesOfEvent_withNoPerformances_returnsEmptyList() {
        Long eventId = 999L;
        when(performanceService.getPerformancesByEventId(eventId)).thenReturn(Collections.emptyList());

        ResponseEntity<List<PerformanceDetailDto>> response = eventEndpoint.getPerformancesOfEvent(eventId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
        verify(performanceService, times(1)).getPerformancesByEventId(eventId);
    }

    @Test
    void getEventById_withValidId_returnsEvent() {
        Long eventId = 1L;
        EventDetailDto mockEvent = new EventDetailDto();
        mockEvent.setId(eventId);
        mockEvent.setName("Test Event");
        mockEvent.setDescription("Test Description");
        
        when(eventService.getEventById(eventId)).thenReturn(mockEvent);

        ResponseEntity<EventDetailDto> response = eventEndpoint.getEventById(eventId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(eventId, response.getBody().getId());
        assertEquals("Test Event", response.getBody().getName());
        assertEquals("Test Description", response.getBody().getDescription());
        verify(eventService, times(1)).getEventById(eventId);
    }

    @Test
    void getEventById_withNonExistentId_throwsNotFoundException() {
        Long nonExistentId = 999L;
        when(eventService.getEventById(nonExistentId)).thenThrow(new NotFoundException("Event with ID " + nonExistentId + " not found"));

        assertThrows(NotFoundException.class, () -> eventEndpoint.getEventById(nonExistentId));
        verify(eventService, times(1)).getEventById(nonExistentId);
    }
}
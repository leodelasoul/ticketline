package at.ac.tuwien.sepr.groupphase.backend.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({"test", "generateData"})
@SpringBootTest
class EventGenerationTest {

    @Autowired
    private EventRepository eventRepository;

    @Test
    void getAllGeneratedEvents() {
        List<Event> events = eventRepository.findAll();
        assertThat(events).hasSize(60);
    }

    @Test
    void getFirstGeneratedEvent() {
        Event event = eventRepository.findEventById(1L);
        assertThat(event.getName()).isEqualTo("Event 1");
        assertThat(event.getDescription()).isEqualTo("Event Description 1");
        assertThat(event.getVenue().getId()).isEqualTo(2);
        assertThat(event.getVenue().getName()).isEqualTo("Venue 1");
    }

    @Test
    void getSecondGeneratedEvent() {
        Event event = eventRepository.findEventById(2L);
        assertThat(event.getName()).isEqualTo("Event 2");
        assertThat(event.getDescription()).isEqualTo("Event Description 2");
        assertThat(event.getVenue().getId()).isEqualTo(3);
        assertThat(event.getVenue().getName()).isEqualTo("Venue 2");
    }
}

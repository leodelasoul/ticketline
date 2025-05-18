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

    private static final String IpsumLorem = """
         Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod
         tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.
         At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren,
         no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing
         elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.
          At vero eos et accusam et justo duo dolores et e""";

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
        assertThat(event.getDescription()).isEqualTo("Event Description 1" + IpsumLorem);
        assertThat(event.getVenue().getId()).isEqualTo(2);
        assertThat(event.getVenue().getName()).isEqualTo("Venue 1");
    }

    @Test
    void getSecondGeneratedEvent() {
        Event event = eventRepository.findEventById(2L);
        assertThat(event.getName()).isEqualTo("Event 2");
        assertThat(event.getDescription()).isEqualTo("Event Description 2" + IpsumLorem);
        assertThat(event.getVenue().getId()).isEqualTo(3);
        assertThat(event.getVenue().getName()).isEqualTo("Venue 2");
    }
}

package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    private static final int NUMBER_OF_EVENTS_TO_GENERATE = 60;
    private static final String TEST_EVENT_NAME = "Event";
    private static final String TEST_EVENT_DESCRIPTION = "Event Description";
    private byte[] image;
    private static final String mimeType = "image/png"; //be careful when chanign testimage, type is hardcoded

    private static final String loremFiveHundred = """
         Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod
         tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.
         At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren,
         no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing
         elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.
          At vero eos et accusam et justo duo dolores et e""";


    @Autowired
    public EventDataGenerator(EventRepository eventRepository, VenueRepository venueRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
    }

    public void generateData() {
        if (eventRepository.count() > 0) {
            LOGGER.info("Events already generated");
        } else {
            LOGGER.info("Loading example image");
            try {
                image = new ClassPathResource("test-data/example.png").getContentAsByteArray();
            } catch (IOException e) {
                LOGGER.error("Could not read test-data/example.png", e);
            }

            List<Event> events = generateEvents();
            LOGGER.info("Successfully generated {} events", events.size());
        }
    }

    private List<Event> generateEvents() {
        List<Event> events = new ArrayList<>();
        try {
            LOGGER.info("generating {} event entries", NUMBER_OF_EVENTS_TO_GENERATE);
            int selector = EventType.values().length;
            for (int i = 1; i <= NUMBER_OF_EVENTS_TO_GENERATE; i++) {
                Event.EventBuilder eventBuilder = Event.builder()
                    .name(TEST_EVENT_NAME + " " + i)
                    .description(TEST_EVENT_DESCRIPTION + " " + i + loremFiveHundred)
                    .type(EventType.values()[i % selector])
                    .venue(venueRepository.getReferenceById(i % (venueRepository.count() - 2) + 1));

                if (i % 10 == 0) {
                    eventBuilder.image(image).mimeType(mimeType);
                }
                Event event = eventBuilder.build();
                LOGGER.debug("Generating event {}", event);
                eventRepository.save(event);
                events.add(event);
            }
        } catch (Exception e) {
            LOGGER.error("error generating events" + e.getMessage(), e);
        }
        return events;
    }
}



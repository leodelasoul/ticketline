package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;


import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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


    @Autowired
    public EventDataGenerator(EventRepository eventRepository, VenueRepository venueRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
    }

    public void generateData() {
        if (eventRepository.count() > 0) {
            LOGGER.info("Events already generated");
        } else {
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
                Event event = Event.EventBuilder.anEvent()
                    .withName(TEST_EVENT_NAME + " " + i)
                    .withDescription(TEST_EVENT_DESCRIPTION + " " + i)
                    .withType(EventType.values()[i % selector])
                    .withVenue(venueRepository.getReferenceById(i % (venueRepository.count() - 2) + 1))
                    .build();
                LOGGER.debug("Generating event {}", event);
                eventRepository.save(event);
                events.add(event);
            }
        } catch (Exception e) {
            LOGGER.error("error generating events", e);
        }
        return events;
    }
}



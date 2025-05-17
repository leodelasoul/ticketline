package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.lang.invoke.MethodHandles;
import java.util.Comparator;
import java.util.List;

@Service
public class EventService implements IEventService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final EventMapper eventMapper;
    private final EventRepository eventRepository;

    public EventService(EventRepository performanceRepository, EventMapper eventMapper, EventRepository eventRepository) {
        this.eventMapper = eventMapper;
        this.eventRepository = eventRepository;
    }


    @Override
    public ImageDto getImageById(Long id) {
        LOG.info("Fetching image for event with id {}", id);
        //TODO Validation and throw Exceptions for invalid image, imagetype, and NotFound
        Event event = eventRepository.findEventById(id);
        return eventMapper.toImageDto(event);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventListDto> getUpcomingEventsPage(Pageable pageable) {
        List<Event> events = eventRepository.findAllWithUpcomingPerformances();

        List<EventListDto> sortedDtos = events.stream()
            .map(eventMapper::toListDto)
            .sorted(Comparator.comparing(EventListDto::getFirstPerformanceDate))
            .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), sortedDtos.size());

        List<EventListDto> pageContent = sortedDtos.subList(start, end);
        return new PageImpl<>(pageContent, pageable, sortedDtos.size());
    }

}

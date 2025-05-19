package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEventService;
import jakarta.validation.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EventService implements IEventService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final EventMapper eventMapper;
    private final EventRepository eventRepository;
    private final PerformanceRepository performanceRepository;

    public EventService(EventMapper eventMapper, EventRepository eventRepository, PerformanceRepository performanceRepository) {
        this.eventMapper = eventMapper;
        this.eventRepository = eventRepository;
        this.performanceRepository = performanceRepository;
    }


    @Override
    public ImageDto getImageById(Long id) {
        LOG.info("Fetching image for event with id {}", id);

        Event event = eventRepository.findEventById(id);
        if (event == null) {
            throw new NotFoundException("Event with ID " + id + " not found");
        }

        if (event.getImage() == null) {
            throw new NotFoundException("Image not found for event ID " + id);
        }

        String mimeType = event.getMimeType();
        if (mimeType == null || mimeType.isBlank()) {
            LOG.warn("Missing MIME type for image of event ID {}", id);
            throw new ValidationException("MIME type is missing for event ID " + id);
        }

        try {
            MediaType.parseMediaType(mimeType);
        } catch (InvalidMediaTypeException e) {
            LOG.warn("Invalid MIME type '{}' for event ID {}", mimeType, id);
            throw new ValidationException("Invalid MIME type for event ID " + id);
        }

        return eventMapper.toImageDto(event);
    }

    /*

    @Transactional(readOnly = true)
    @Override
    public Page<EventListDto> getUpcomingEventsPage(Pageable pageable) {
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            throw new PaginationException("Page size must be between 1 and 100");
        }

        Page<Event> eventPage = eventRepository.findUpcomingSortedByFirstPerformance(pageable);

        List<EventListDto> content = eventPage
            .stream()
            .map(eventMapper::toListDto)
            .toList();

        return new PageImpl<>(content, pageable, eventPage.getTotalElements());
    }

     */



    @Transactional(readOnly = true)
    @Override
    public Page<EventListDto> getUpcomingEventsPage(Pageable pageable) {
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            throw new PaginationException("Page size must be between 1 and 100");
        }

        return eventRepository.findUpcomingEvents(pageable);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable) {
        LOG.debug("Search for event with {}", searchParameters);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            throw new PaginationException("Page size must be between 1 and 100");
        }


        return eventRepository.searchEventsPage(
            searchParameters.getSearchTerm(),
            searchParameters.getType(),
            searchParameters.getDateAfter() == null ? null : searchParameters.getDateAfter().atTime(LocalTime.MAX),
            searchParameters.getDateBefore() == null ? null : searchParameters.getDateBefore().atStartOfDay(),
            searchParameters.getPriceLowerThan(),
            searchParameters.getPriceHigherThan(),
            pageable
        );
    }


    /*
    old lazy load method
    @Override
    @Transactional(readOnly = true)
    public Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable) {
        LOG.debug("Search for event with {}", searchParameters);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            throw new PaginationException("Page size must be between 1 and 100");
        }

        Page<Event> eventPage = eventRepository.searchEventsPage(
            searchParameters.getSearchTerm(),
            searchParameters.getType(),
            searchParameters.getDateAfter(),
            searchParameters.getDateBefore(),
            searchParameters.getPriceLowerThan(),
            searchParameters.getPriceHigherThan(),
            pageable
        );

        List<EventListDto> content = eventPage
            .stream()
            .map(eventMapper::toListDto)
            .toList();

        return new PageImpl<>(content, pageable, eventPage.getTotalElements());
        }
     */
}

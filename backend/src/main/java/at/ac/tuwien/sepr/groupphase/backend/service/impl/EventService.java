package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TopEventDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;


@Service
public class EventService implements IEventService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventMapper eventMapper;


    @Override
    public ImageDto getImageById(Long id) {
        LOG.trace("Fetching image for event with id {}", id);

        Event event = eventRepository.findEventById(id);
        if (event == null) {
            LOG.warn("Event not found {}", id);
            throw new NotFoundException("Event with ID " + id + " not found");
        }

        if (event.getImage() == null) {
            LOG.warn("Image not found for event ID {}", id);
            throw new NotFoundException("Image not found for event ID " + id);
        }

        String mimeType = event.getMimeType();
        if (mimeType == null || mimeType.isBlank()) {
            LOG.warn("Missing MIME type for image of event ID {}", id);
            throw new IllegalArgumentException("MIME type is missing for event ID " + id);
        }

        try {
            MediaType.parseMediaType(mimeType);
        } catch (InvalidMediaTypeException e) {
            LOG.warn("Invalid MIME type '{}' for event ID {}", mimeType, id);
            throw new IllegalArgumentException("Invalid MIME type for event ID " + id);
        }

        return eventMapper.toImageDto(event);
    }


    @Override
    public Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable) {
        LOG.debug("Search for event with {}", searchParameters);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            LOG.warn("Invalid page size requested: {}", pageable.getPageSize());
            throw new PaginationException("Page size must be between 1 and 100");
        }


        return eventRepository.searchEventsPage(
            searchParameters.getSearchTerm(),
            searchParameters.getType(),
            searchParameters.getDateAfter() == null ? null : searchParameters.getDateAfter().atTime(LocalTime.MAX),
            searchParameters.getDateBefore() == null ? null : searchParameters.getDateBefore().atStartOfDay(),
            searchParameters.getPriceLowerThan(),
            searchParameters.getPriceHigherThan(),
            searchParameters.getOnlyUpcoming(),
            pageable
        );
    }

    public List<TopEventDto> getTopTenEvents(String monthName, EventType eventType) {
        Month requestedMonth;
        try {
            requestedMonth = Month.valueOf(monthName.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid month name provided: {}", monthName);
            throw new IllegalArgumentException("Invalid month name: " + monthName);
        }

        LocalDate today = LocalDate.now();
        int currentMonthValue = today.getMonthValue();
        int currentYear = today.getYear();

        int targetYear = requestedMonth.getValue() < currentMonthValue ? currentYear + 1 : currentYear;

        YearMonth yearMonth = YearMonth.of(targetYear, requestedMonth);
        LocalDateTime from = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime to = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

        return eventRepository.findTopTenBestSellingEventsByMonth(
            eventType,
            from,
            to,
            PageRequest.of(0, 10)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public EventDetailDto getEventById(Long id) {
        LOG.info("Fetching event with id {}", id);
        Event event = eventRepository.findEventById(id);
        if (event == null) {
            throw new NotFoundException("Event with ID " + id + " not found");
        }
        return eventMapper.toDetailDto(event);
    }
}
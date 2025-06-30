package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PriceRangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SectorWithPriceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TopEventDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ImageProcessingException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.EventMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapping.PerformanceMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import at.ac.tuwien.sepr.groupphase.backend.scheduler.Scheduler;
import at.ac.tuwien.sepr.groupphase.backend.service.IEventService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;


@Service
public class EventService implements IEventService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final LocalDateTime timestamp = LocalDateTime.now();

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final StageRepository stageRepository;
    private final ArtistRepository artistRepository;
    private final SectorRepository sectorRepository;
    private final EventMapper eventMapper;
    private final PerformanceMapper performanceMapper;
    private final PerformanceRepository performanceRepository;
    private final PriceRepository priceRepository;
    private final Scheduler scheduler;


    @Autowired
    public EventService(
        EventRepository eventRepository,
        VenueRepository venueRepository,
        StageRepository stageRepository,
        ArtistRepository artistRepository,
        SectorRepository sectorRepository,
        EventMapper eventMapper,
        PerformanceMapper performanceMapper,
        PerformanceRepository performanceRepository,
        PriceRepository priceRepository, Scheduler scheduler
    ) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.stageRepository = stageRepository;
        this.artistRepository = artistRepository;
        this.sectorRepository = sectorRepository;
        this.eventMapper = eventMapper;
        this.performanceMapper = performanceMapper;
        this.performanceRepository = performanceRepository;
        this.priceRepository = priceRepository;
        this.scheduler = scheduler;
    }


    @Override
    public ImageDto getImageById(Long id) {
        LOGGER.debug("Fetching image for event with id {}", id);

        Event event = eventRepository.findEventById(id);
        if (event == null) {
            LOGGER.warn("Event not found {}", id);
            throw new NotFoundException("Event with ID " + id + " not found");
        }

        if (event.getImage() == null) {
            LOGGER.warn("Image not found for event ID {}", id);
            throw new NotFoundException("Image not found for event ID " + id);
        }

        String mimeType = event.getMimeType();
        if (mimeType == null || mimeType.isBlank()) {
            LOGGER.warn("Missing MIME type for image of event ID {}", id);
            throw new IllegalArgumentException("MIME type is missing for event ID " + id);
        }

        try {
            MediaType.parseMediaType(mimeType);
        } catch (InvalidMediaTypeException e) {
            LOGGER.warn("Invalid MIME type '{}' for event ID {}", mimeType, id);
            throw new IllegalArgumentException("Invalid MIME type for event ID " + id);
        }

        return eventMapper.toImageDto(event);
    }


    @Override
    public Page<EventListDto> search(EventSearchDto searchParameters, Pageable pageable) {
        LOGGER.debug("Search for event with {}", searchParameters);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            LOGGER.warn("Invalid page size requested: {}", pageable.getPageSize());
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
        LOGGER.debug("Fetching top 10 events for month {} with event type {}", monthName, eventType);
        Month requestedMonth;
        try {
            requestedMonth = Month.valueOf(monthName.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Invalid month name provided: {}", monthName);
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
        LOGGER.debug("Fetching event with id {}", id);
        Event event = eventRepository.findEventById(id);
        if (event == null) {
            throw new NotFoundException("Event with ID " + id + " not found");
        }
        return eventMapper.toDetailDto(event);
    }

    @Transactional
    @Override
    public EventDetailDto createEvent(EventCreateDto eventCreateDto, MultipartFile image) throws ConflictException {
        LOGGER.debug("Create({})", eventCreateDto);

        Venue venue = venueRepository.findById(eventCreateDto.getVenue().getId())
            .orElseThrow(() -> new NotFoundException("Venue not found"));

        List<String> conflictErrors = new ArrayList<>();

        for (PerformanceCreateDto performanceDto : eventCreateDto.getPerformances()) {
            LocalDateTime startTime = performanceDto.getStartTime();
            LocalDateTime endTime = startTime.plusMinutes(performanceDto.getDuration());

            int conflicts = performanceRepository.countConflictingPerformances(startTime, endTime);

            if (conflicts > 0) {
                String artistName = performanceDto.getArtist().getName();
                String stageName = performanceDto.getStage().getName();

                String message = String.format(
                    "Performance by %s starting at %s has %d time conflicts at stage: %s.",
                    artistName, startTime, conflicts, stageName
                );
                conflictErrors.add(message);
            }
        }

        if (!conflictErrors.isEmpty()) {
            throw new ConflictException("Time conflict", conflictErrors);
        }

        Event event = eventMapper.toEventEntity(eventCreateDto, venue);

        if (image != null && !image.isEmpty()) {
            String mimeType = image.getContentType();
            if (mimeType != null && mimeType.startsWith("image/")) {
                try {
                    event.setImage(image.getBytes());
                    event.setMimeType(mimeType);
                } catch (IOException e) {
                    throw new ImageProcessingException("Failed to read the uploaded image", e);
                }
            } else {
                throw new ImageProcessingException("Uploaded file is not an image");
            }
        }

        Event createdEvent = eventRepository.save(event);

        for (PerformanceCreateDto performanceDto : eventCreateDto.getPerformances()) {
            Stage stage = stageRepository.findStageById(performanceDto.getStage().getId());
            Artist artist = artistRepository.findById(performanceDto.getArtist().getId()).get();

            Performance performance = performanceMapper.toPerformanceEntity(performanceDto, artist, stage, event);
            performanceRepository.save(performance);
            scheduler.schedulePickUpReservationDeleteTask(performance.getStartTime().minusMinutes(30), performance);


            for (SectorWithPriceDto sectorWithPriceDto : performanceDto.getSectorsWithPrices()) {
                Sector sector = sectorRepository.findSectorById(sectorWithPriceDto.getId());
                Price price = Price.builder()
                    .sector(sector)
                    .performance(performance)
                    .price(sectorWithPriceDto.getPrice())
                    .build();
                priceRepository.save(price);
            }
        }

        return eventMapper.toDetailDto(createdEvent);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<EventListDto> filterEvents(String searchTerm, Double priceLower, Double priceUpper, Pageable pageable) {
        LOGGER.debug("Filtering event with {}, {}, {}", searchTerm, priceLower, priceUpper);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            LOGGER.warn("Invalid page size requested: {}", pageable.getPageSize());
            throw new PaginationException("Page size must be between 1 and 100");
        }
        List<String> tokens = (searchTerm == null || searchTerm.isBlank())
            ? List.of()
            : Arrays.stream(searchTerm.trim().split("\\s+"))
            .map(String::toLowerCase)
            .toList();

        Double low = (priceLower != null && priceLower > 0) ? priceLower : null;
        Double high = (priceUpper != null && priceUpper <= 1000000000) ? priceUpper : null;

        Specification<Event> spec = (root, query, cb) -> {
            query.distinct(true);

            Join<Event, Performance> perf = root.join("performances", JoinType.INNER);
            Join<Performance, Price> price = perf.join("prices", JoinType.LEFT);
            Predicate pricePred = cb.conjunction();
            if (low != null) {
                pricePred = cb.and(pricePred,
                    cb.greaterThanOrEqualTo(price.get("price"), low.floatValue()));
            }
            if (high != null) {
                pricePred = cb.and(pricePred,
                    cb.lessThanOrEqualTo(price.get("price"), high.floatValue()));
            }

            Predicate tokenPred = cb.conjunction();
            for (String tok : tokens) {
                String pattern = "%" + tok + "%";
                Join<Performance, ?> artist = perf.join("artist", JoinType.LEFT);
                tokenPred = cb.and(tokenPred, cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("venue").get("name")), pattern),
                    cb.like(cb.lower(root.get("venue").get("city")), pattern),
                    cb.like(cb.lower(root.get("type").as(String.class)), pattern),
                    cb.like(cb.lower(artist.get("name")), pattern),
                    cb.like(cb.function(
                        "TO_CHAR", String.class,
                        perf.get("startTime"),
                        cb.literal("DD.MM.YYYY")
                    ), pattern)
                ));
            }
            Predicate upcoming = cb.greaterThan(perf.get("startTime"), timestamp);
            return cb.and(upcoming, pricePred, tokenPred);
        };

        Sort sort = Sort.by("performances.startTime").ascending()
            .and(Sort.by("id").ascending());
        pageable = PageRequest.of(pageable.getPageNumber(),
            pageable.getPageSize(),
            pageable.getSortOr(sort));

        List<Event> events = eventRepository.findAll(spec);
        List<EventListDto> eventsDto = events.stream()
            .map(EventMapper::toEventListDto)
            .filter(dto -> dto.getFirstPerformanceDate().isAfter(timestamp))
            .sorted(Comparator.comparing(EventListDto::getFirstPerformanceDate))
            .toList();
        int total = eventsDto.size();
        int pageNum = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int currentPageEntryCount = pageNum * pageSize;
        int nextPageEntryCount = Math.min(currentPageEntryCount + pageSize, total);

        List<EventListDto> content = (currentPageEntryCount < nextPageEntryCount)
            ? eventsDto.subList(currentPageEntryCount, nextPageEntryCount)
            : Collections.emptyList();

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public PriceRangeDto getPriceRange() {
        LOGGER.debug("Getting price range");
        List<Float> mm = priceRepository.findGlobalMinMaxPrices();

        if (mm == null || mm.isEmpty()) {
            throw new IllegalArgumentException("Price range not found");
        }

        Float rawMin;
        Float rawMax;

        if (mm.size() == 1) {
            rawMin = rawMax = mm.getFirst();
        } else {
            rawMin = mm.getFirst();
            rawMax = mm.getLast();
        }

        if (rawMin == null || rawMax == null) {
            throw new IllegalStateException("Database returned null for min or max price: " + mm);
        }

        double min = rawMin.doubleValue();
        double max = rawMax.doubleValue();

        if (max < min) {
            throw new IllegalStateException(
                String.format("Max price (%f) is less than min price (%f)", max, min)
            );
        }

        return new PriceRangeDto(min, max);
    }
}
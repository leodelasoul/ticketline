package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.EventSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ImageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PerformanceDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.PriceRangeDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TopEventDto;
import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.service.IEventService;
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ValidMonth;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping("/api/v1/event")
public class EventEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final IEventService eventService;
    private final IPerformanceService performanceService;

    public EventEndpoint(IEventService eventService, IPerformanceService performanceService) {
        this.eventService = eventService;
        this.performanceService = performanceService;
    }

    /**
     * Retrieves and returns the image associated with a specific event.
     *
     * @return image of event if it exists
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getEventImage(@PathVariable("id") Long id) {
        LOGGER.info("GET api/v1/event/{}/image", id);

        ImageDto imageDto = eventService.getImageById(id);
        MediaType mediaType = MediaType.parseMediaType(imageDto.getMimeType());

        return ResponseEntity.ok()
            .contentType(mediaType)
            .body(imageDto.getImage());
    }


    /**
     * searches for events by search params.
     *
     * @param searchParameters optional search params
     * @param pageable         send by the frontend to ask for a specfic page of all found events
     * @return page of found events
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/search")
    public ResponseEntity<Page<EventListDto>> search(@Valid EventSearchDto searchParameters,
                                                     @PageableDefault(20) Pageable pageable) {
        LOGGER.info("GET " + "/api/v1/event/search");
        LOGGER.debug("request parameters: {}", searchParameters);
        Page<EventListDto> users = eventService.search(searchParameters, pageable);
        return ResponseEntity.ok(users);
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/top-events")
    public List<TopEventDto> getTopEvents(
        @RequestParam(value = "eventType", required = false) EventType eventType,
        @RequestParam("month") @ValidMonth String month) {
        LOGGER.info("GET " + "/api/v1/event/top-events");
        LOGGER.debug("request parameters: event type = {}, month = {}", eventType, month);
        return eventService.getTopTenEvents(month, eventType);
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}/performances")
    public ResponseEntity<List<PerformanceDetailDto>> getPerformancesOfEvent(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/event/{}/performances", id);
        List<PerformanceDetailDto> performances = performanceService.getPerformancesByEventId(id);
        return ResponseEntity.ok(performances);
    }

    /**
     * Retrieves a specific event by its ID.
     *
     * @param id the ID of the event to retrieve
     * @return the event with the specified ID
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/{id}")
    public ResponseEntity<EventDetailDto> getEventById(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/event/{}", id);
        EventDetailDto event = eventService.getEventById(id);
        return ResponseEntity.ok(event);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EventDetailDto> createEvent(
        @RequestPart(value = "image", required = false) MultipartFile image,
        @RequestPart(value = "event") @Valid EventCreateDto dto) throws ConflictException {
        LOGGER.info("POST /api/v1/event");
        LOGGER.debug("create event dto : {}", dto);

        EventDetailDto createdEvent = eventService.createEvent(dto, image);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
    }


    /**
     * Gets events based on given search criteria.
     *
     * @param searchTerm the keyword(s) that are searched through the events
     * @param priceLower lower bound for the price range
     * @param priceUpper upper bound for the price range
     * @param pageable   the pagination and sorting configuration.
     * @return an ordered list of filtered events
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/filter")
    public ResponseEntity<Page<EventListDto>> filterEvents(
        @RequestParam(value = "searchTerm", required = false) String searchTerm,
        @RequestParam(value = "priceLower", required = false) Double priceLower,
        @RequestParam(value = "priceUpper", required = false) Double priceUpper,
        @PageableDefault(size = 10, sort = {"performances.startTime", "id"}, direction = Sort.Direction.ASC) Pageable pageable
    ) {
        LOGGER.info("GET /api/v1/event/filter");
        LOGGER.debug("request parameters: SearchTerm {}, PriceLower {}, PriceUpper {}", searchTerm, priceLower, priceUpper);
        Page<EventListDto> page = eventService.filterEvents(searchTerm, priceLower, priceUpper, pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Gets the lowest and highest costing prices for the price slider.
     *
     * @return a dto that contains the lowest and highest price
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/price-range")
    public PriceRangeDto priceRange() {
        LOGGER.info("GET /api/v1/event/price-range");
        return eventService.getPriceRange();
    }
}

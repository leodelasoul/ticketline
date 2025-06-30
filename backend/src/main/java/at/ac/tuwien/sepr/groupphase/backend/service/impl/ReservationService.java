package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithPerformanceAndStatusDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.ReservationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.scheduler.Scheduler;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.lang.invoke.MethodHandles;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservationService implements IReservationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final PriceRepository priceRepository;
    private final PerformanceRepository performanceRepository;
    private final Scheduler scheduler;
    private final IEmailService emailService;


    private final Environment environment;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository, ReservationMapper reservationMapper, PriceRepository priceRepository, PerformanceRepository performanceRepository,
                              Scheduler scheduler, IEmailService emailService, Environment environment) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.priceRepository = priceRepository;
        this.performanceRepository = performanceRepository;
        this.scheduler = scheduler;
        this.emailService = emailService;
        this.environment = environment;
    }

    @PostConstruct
    @Transactional
    public void init() {
        LOGGER.info("Initializing Schedulers for Reservations");
        if (!(environment.matchesProfiles("test"))) {
            scheduler.startUpClearPendingReservations();
            List<Performance> pastPerformances = performanceRepository.findPerformanceByStartTimeBefore(LocalDateTime.now().plusMinutes(30));
            for (Performance performance : pastPerformances) {
                scheduler.startUpClearPickUpReservations(performance);
            }
            List<Performance> futurePerformances = performanceRepository.findPerformanceByStartTimeAfter(LocalDateTime.now().plusMinutes(30));
            for (Performance performance : futurePerformances) {
                scheduler.schedulePickUpReservationDeleteTask(performance.getStartTime().minusMinutes(30), performance);
            }
        }
    }

    @Override
    public Page<ReservationGroupDto> getReservationGroupByUserId(String email, Pageable pageable) {

        LOGGER.debug("Get reservations group page {} with size {} of {}", pageable.getPageNumber(), pageable.getPageSize(), email);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            LOGGER.warn("Invalid page size requested: {}", pageable.getPageSize());
            throw new PaginationException("Page size must be between 1 and 100");
        }

        Page<Long> pageOfReservationNumbers = reservationRepository.findDistinctReservationNumbersByUserEmail(email, pageable);
        List<Long> numbers = pageOfReservationNumbers.getContent();

        if (numbers.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, pageOfReservationNumbers.getTotalElements());
        }

        List<Reservation> reservations = reservationRepository.findAllByUserEmailAndReservationNumber(email, numbers);


        List<ReservationGroupDto> reservationGroupDtos = reservations.stream()
            .collect(Collectors.groupingBy(Reservation::getNumber, Collectors.toList()
            ))
            .values().stream()
            .sorted(Comparator.comparing(
                group -> group.stream()
                    .map(Reservation::getDate)
                    .max(Comparator.naturalOrder())
                    .orElse(null),
                Comparator.reverseOrder()
            ))
            .map(reservationMapper::toReservationGroupDto)
            .toList();

        return new PageImpl<>(reservationGroupDtos, pageable, pageOfReservationNumbers.getTotalElements());
    }

    @Transactional
    @Override
    public long createReservation(List<SeatWithPerformanceAndStatusDto> seats, boolean checkout) throws ValidationException {
        LOGGER.debug("Creating reservation {} with checkout = {}", seats, checkout);
        List<String> errors = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        Optional<Performance> performance = this.performanceRepository.findById(seats.getFirst().getPerformanceId());
        if (performance.isPresent()) {
            if (!checkout) {
                int sizeOfReservedSeats = reservationRepository.findReservationByPerformanceIdAndUserIdAndStatus(seats.getFirst().getPerformanceId(), seats.getFirst().getUserId(), ReservationStatus.PICKUP).size();
                if (sizeOfReservedSeats + seats.size() > 10) {
                    if (seats.size() > 10) {
                        errors.add("Reservation with size of 10 seats exceeded");
                    } else {
                        errors.add("Total number of Reservation for your user is exceeded");
                    }
                }
            }
            Duration timeDifference = Duration.between(now, performance.get().getStartTime());
            if (timeDifference.isZero() || timeDifference.isNegative())  {
                LOGGER.warn("Cant reserve or purchase seat for performance that already started for id:  {}", performance.get().getId());
                errors.add("Cant reserve or purchase seat for performance that already started");
            } else if (timeDifference.toMinutes() < 30 && !checkout) {
                LOGGER.warn("Cant reserve seat for performance starting in 30 minutes for id:  {}", performance.get().getId());
                errors.add("Cant reserve seat for performance starting in 30 minutes");
            }
        }

        Set<Long> uniqueSeatIds = new HashSet<>();
        List<Long> duplicateSeatIds = new ArrayList<>();
        for (SeatWithPerformanceAndStatusDto seat : seats) {
            Long seatId = seat.getId();
            if (!uniqueSeatIds.add(seatId)) {
                duplicateSeatIds.add(seatId);
            }
        }
        if (!duplicateSeatIds.isEmpty()) {
            LOGGER.warn("Duplicate seat IDs found: {}", duplicateSeatIds);
            errors.add("Duplicated seats present");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation errors", errors);
        }
        long reservationNumber = this.reservationRepository.findMaxReservationNumber() + 1;
        ReservationStatus status = ReservationStatus.PICKUP;
        if (checkout) {
            status = ReservationStatus.PENDING;
        }
        for (SeatWithPerformanceAndStatusDto seat : seats) {
            this.reservationRepository.save(reservationNumber, status.name(), LocalDateTime.now(), seat.getPerformanceId(), seat.getId(), seat.getUserId());
        }
        if (checkout) {
            LOGGER.info("Time sanity check: {}", now);
            scheduler.schedulePendingReservationDeleteTask(now.plusMinutes(5), reservationNumber);
        } else {
            emailService.sendReservationConfirmationEmail(seats.getFirst().getUserId(), reservationNumber);
        }
        return reservationNumber;
    }

    @Override
    @Transactional
    public int delete(ReservationGroupDto reservations) {
        LOGGER.debug("Deleting reservation {}", reservations);
        if (reservations.getSeats().size() == 1) {
            this.reservationRepository.deleteById(reservations.getSeats().getFirst().getReservationId());
            return 1;
        } else {
            return this.reservationRepository.deleteAllByNumber(reservations.getReservationNumber());
        }
    }
}

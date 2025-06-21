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
import at.ac.tuwien.sepr.groupphase.backend.service.IPerformanceService;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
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

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final PriceRepository priceRepository;
    private final PerformanceRepository performanceRepository;


    @Autowired
    public ReservationService(ReservationRepository reservationRepository, ReservationMapper reservationMapper, PriceRepository priceRepository, PerformanceRepository performanceRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.priceRepository = priceRepository;
        this.performanceRepository = performanceRepository;
    }


    @Override
    public Page<ReservationGroupDto> getReservationGroupByUserId(String email, Pageable pageable) {

        LOG.debug("Get reservations group page {} with size {} of {}", pageable.getPageNumber(), pageable.getPageSize(), email);
        if (pageable.getPageSize() > 100 || pageable.getPageSize() < 1) {
            LOG.warn("Invalid page size requested: {}", pageable.getPageSize());
            throw new PaginationException("Page size must be between 1 and 100");
        }

        Page<Long> pageOfReservationNumbers = reservationRepository.findDistinctReservationNumbersByUserEmail(email, pageable);
        List<Long> numbers = pageOfReservationNumbers.getContent();

        if (numbers.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, pageOfReservationNumbers.getTotalElements());
        }

        List<Reservation> reservations = reservationRepository.findAllByUserEmailAndReservationNumber(email, numbers);



        List<Long> seatIds = reservations.stream()
            .map(r -> r.getSeat().getId())
            .collect(Collectors.toList());

        List<Object[]> rawResults = priceRepository.findSeatIdAndPriceBySeatIdsAndPerformance(seatIds, reservations.getFirst().getPerformance().getId());

        Map<Long, Float> seatPriceMap = rawResults.stream()
            .collect(Collectors.toMap(
                row -> (Long) row[0],
                row -> (Float) row[1]
            ));

        List<ReservationGroupDto> reservationGroupDtos = reservations.stream()
            .collect(Collectors.groupingBy(Reservation::getNumber, Collectors.toList()
            ))
            .values().stream()
            .sorted(Comparator.comparing(
                group -> group.stream()
                    .map(Reservation::getDate)
                    .max(Comparator.naturalOrder())
                    .orElse(null)
            ))
            .map(group -> reservationMapper.toReservationGroupDto(group, seatPriceMap))
            .toList();

        return new PageImpl<>(reservationGroupDtos, pageable, pageOfReservationNumbers.getTotalElements());
    }

    @Transactional
    @Override
    public int createReservation(List<SeatWithPerformanceAndStatusDto> seats, boolean isCheckout) throws ValidationException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(seats, "seats");
        List<String> errors = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        Optional<Performance> performance = this.performanceRepository.findById(seats.getFirst().getPerformanceId());
        if (performance.isPresent()) {
            Duration timeDifference = Duration.between(now, performance.get().getStartTime());
            if (timeDifference.toMinutes() < 30) {
                LOG.debug("Cant reserve seat for performance starting in 30 minutes for id:  {}", performance.get().getId());
                errors.add("Cant reserve seat for performance starting in 30 minutes");
            }
        }

        if (seats.size() > 10) {
            LOG.debug("Max size of 10 reservations breached with {} seats", seats.size());
            errors.add("No more than 10 seats reserved");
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
            LOG.debug("Duplicate seat IDs found: " + duplicateSeatIds);
            errors.add("Duplicated seats present");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation errors", errors);
        }
        int count = 0;
        long reservationNumber = this.reservationRepository.findMaxReservationNumber() + 1;
        for (SeatWithPerformanceAndStatusDto seat : seats) {
            this.reservationRepository.save(reservationNumber, isCheckout ? ReservationStatus.BOUGHT.name() : ReservationStatus.PICKUP.name(), LocalDateTime.now(), seat.getPerformanceId(), seat.getId(), seat.getUserId());
            count++;
        }
        return count;
    }

    @Override
    @Transactional
    public int delete(ReservationGroupDto reservations) {
        if (reservations.getSeats().size() == 1) {
            this.reservationRepository.deleteById(reservations.getSeats().getFirst().getReservationId());
            return 1;
        } else {
            return this.reservationRepository.deleteAllByNumber(reservations.getReservationNumber());
        }
    }


}

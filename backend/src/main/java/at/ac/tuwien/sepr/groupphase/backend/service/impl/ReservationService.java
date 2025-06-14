package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.ReservationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import java.lang.invoke.MethodHandles;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReservationService implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final PriceRepository priceRepository;

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    @Autowired
    public ReservationService(ReservationRepository reservationRepository, ReservationMapper reservationMapper, PriceRepository priceRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.priceRepository = priceRepository;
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

        System.out.println(seatPriceMap);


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



}

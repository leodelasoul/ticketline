package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.exception.PaginationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.ReservationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    @Autowired
    public ReservationService(ReservationRepository reservationRepository, ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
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
            .map(reservationMapper::toReservationGroupDto)
            .toList();

        return new PageImpl<>(reservationGroupDtos, pageable, pageOfReservationNumbers.getTotalElements());
    }
}

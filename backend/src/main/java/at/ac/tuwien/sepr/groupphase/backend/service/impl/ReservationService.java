package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.mapping.ReservationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository, ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
    }


    @Override
    public Page<ReservationGroupDto> getReservationGroupByUserId(String email, Pageable pageable) {

        Page<Long> pageOfResevationNumbers = reservationRepository.findDistinctReservationNumbersByUserEmail(email, pageable);

        List<Long> numbers = pageOfResevationNumbers.getContent();

        if (numbers.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, pageOfResevationNumbers.getTotalElements());
        }

        List<Reservation> reservations = reservationRepository.findAllByUserEmailAndReservationNumber(email, numbers);


        List<ReservationGroupDto> reservationGroupDtos = reservations.stream()
            .collect(Collectors.groupingBy(
                r -> r.getOrder() != null ? r.getOrder().getId() : r.getNumber(),
                Collectors.toList()
            ))
            .values().stream()
            .map(reservationMapper::toReservationGroupDto)
            .sorted(Comparator.comparing(ReservationGroupDto::getReservationNumber))
            .toList();

        return new PageImpl<>(reservationGroupDtos, pageable, pageOfResevationNumbers.getTotalElements());
    }
}

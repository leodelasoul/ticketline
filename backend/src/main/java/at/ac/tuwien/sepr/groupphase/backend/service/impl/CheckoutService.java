package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutExistingDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithReservationIdDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.ICheckoutService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CheckoutService implements ICheckoutService {

    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final PriceRepository priceRepository;

    @Autowired
    public CheckoutService(UserRepository userRepository, UserMapper userMapper, ReservationRepository reservationRepository, SeatRepository seatRepository, PriceRepository priceRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
        this.priceRepository = priceRepository;
    }

    @Override
    public CheckoutExistingDataDto getExistingCheckoutData(String email) {
        LOG.trace("Fetching existing checkout data by user Email {}", email);
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new NotFoundException("User with email " + email + " not found");
        }

        return userMapper.toCheckoutExistingDataDto(user);
    }

    @Override
    public Map<Long, Float> getPrice(ReservationGroupDto reservationGroupDto) {
        List<SeatWithReservationIdDto> seats = reservationGroupDto.getSeats();
        Long performanceId = reservationGroupDto.getPerformanceId();

        List<Long> seatIds = seats.stream()
            .map(SeatWithReservationIdDto::getSeatId)
            .toList();
        List<String> sectorNames = seats.stream()
            .map(SeatWithReservationIdDto::getSectorName)
            .toList();

        List<Object[]> seatSectorMappings = seatRepository.findSeatIdToSectorId(sectorNames, seatIds);
        Map<Long, Long> seatIdToSectorId = seatSectorMappings.stream()
            .collect(Collectors.toMap(
                m -> (Long) m[0],
                m -> (Long) m[1]
          ));

        List<Long> relevantSectorIds = seatIdToSectorId.values().stream().distinct().toList();
        List<Price> prices = priceRepository.findBySectorIdAndPerformanceID(relevantSectorIds, performanceId);

        Map<Long, Float> sectorIdToPrice = prices.stream()
            .collect(Collectors.toMap(
                p -> p.getSector().getId(),
              Price::getPrice
          ));

        Map<Long, Float> seatIdToPrice = new HashMap<>();
        for (Map.Entry<Long, Long> entry : seatIdToSectorId.entrySet()) {
            Long seatId = entry.getKey();
            Long sectorId = entry.getValue();
            Float price = sectorIdToPrice.get(sectorId);
            seatIdToPrice.put(seatId, price != null ? price : 0f);
        }

        return seatIdToPrice;
    }
}

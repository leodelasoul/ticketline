package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationGroupDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithReservationIdDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.VenueDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    private final VenueMapper venueMapper;
    private final SeatMapper seatMapper;
    private final PriceRepository priceRepository;

    public ReservationMapper(VenueMapper venueMapper, SeatMapper seatMapper, PriceRepository priceRepository) {
        this.venueMapper = venueMapper;
        this.seatMapper = seatMapper;
        this.priceRepository = priceRepository;

    }

    /**
     * Map a group of Reservation entities that all share the same reservation number
     * into one ReservationGroupDto, collecting all the seats.
     */
    public ReservationGroupDto toReservationGroupDto(List<Reservation> group) {
        if (group == null || group.isEmpty()) {
            return null;
        }

        Reservation first = group.get(0);
        var perf = first.getPerformance();
        var event = perf.getEvent();

        List<Long> seatIds = group.stream()
            .map(r -> r.getSeat().getId())
            .collect(Collectors.toList());

        List<Object[]> rawResults = priceRepository.findSeatIdAndPriceBySeatIdsAndPerformance(seatIds, perf.getId());

        Map<Long, Float> priceMap = rawResults.stream()
            .collect(Collectors.toMap(
                row -> (Long) row[0],
                row -> (Float) row[1]
            ));



        VenueDetailDto venueDto = venueMapper.venueToVenueDto(event.getVenue());

        List<SeatWithReservationIdDto> seats = group.stream()
            .map(r -> seatMapper.seatWithReservationIdDto(
                r.getSeat(),
                r.getId(),
                priceMap.get(r.getSeat().getId())
            ))
            .collect(Collectors.toList());

        return ReservationGroupDto.builder()
            .reservationNumber(first.getNumber())
            .orderNumber(first.getOrder() != null ? first.getOrder().getId() : null)
            .reservationStatus(first.getStatus())
            .eventId(event.getId())
            .eventName(event.getName())
            .hasImage(event.getImage() != null)
            .eventType(event.getType())
            .artistName(perf.getArtist().getName())
            .venue(venueDto)
            .startTime(perf.getStartTime())
            .seats(seats)
            .performanceId(perf.getId())
            .reservationTimeStamp(first.getDate())
            .build();
    }
}

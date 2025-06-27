package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithReservationIdDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.CheckoutMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IInvoiceService;
import at.ac.tuwien.sepr.groupphase.backend.service.IOrderService;
import jakarta.transaction.Transactional;
import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService implements IOrderService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final PriceRepository priceRepository;
    private final CheckoutMapper checkoutMapper;
    private final OrderRepository orderRepository;
    private final IInvoiceService invoiceService;
    private final IEmailService emailService;

    @Autowired
    public OrderService(ReservationRepository reservationRepository, SeatRepository seatRepository, PriceRepository priceRepository, CheckoutMapper checkoutMapper,
                        OrderRepository orderRepository, IInvoiceService invoiceService, IEmailService emailService) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
        this.priceRepository = priceRepository;
        this.checkoutMapper = checkoutMapper;
        this.orderRepository = orderRepository;
        this.invoiceService = invoiceService;
        this.emailService = emailService;
    }

    @Override
    public Map<Long, Float> getPrice(ReservationInfoDto reservationInfo) {
        LOGGER.debug("Calculating price for reservationGroupDto with performanceId: {}", reservationInfo.getPerformanceId());

        List<SeatWithReservationIdDto> seats = reservationInfo.getSeats();
        Long performanceId = reservationInfo.getPerformanceId();

        List<Long> seatIds = seats.stream()
            .map(SeatWithReservationIdDto::getSeatId)
            .toList();

        List<String> sectorNames = seats.stream()
            .map(SeatWithReservationIdDto::getSectorName)
            .toList();

        List<Seat> seatSectorMappings = seatRepository.findSeatIdToSectorId(sectorNames, seatIds);
        Map<Long, Long> seatIdToSectorId = seatSectorMappings.stream()
            .collect(Collectors.toMap(
                Seat::getId,
                seat -> seat.getSector().getId()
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

    @Transactional
    @Override
    public Long buyReservedTickets(CheckoutDto checkoutDto, String email) {
        LOGGER.debug("Processing checkout for {}, with email {}", checkoutDto, email);
        Order order = checkoutMapper.toOrder(checkoutDto);
        Order savedOrder = orderRepository.save(order);
        invoiceService.createInvoice(savedOrder.getId());
        Long reservationNumber = checkoutDto.getReservationInfo().getReservationNumber();
        if (! reservationRepository.existsByNumber(reservationNumber)) {
            throw new NotFoundException("The given reservation does not exist");
        }
        reservationRepository.updateReservationToBought(ReservationStatus.BOUGHT, savedOrder.getId(), reservationNumber, email);
        emailService.sendOrderConfirmationEmail(savedOrder);
        return savedOrder.getId();
    }

    @Override
    @Transactional
    public Long buySingleTicket(CheckoutDto checkoutDto, String email) {
        LOGGER.debug("Processing single ticket checkout {}, with email {}", checkoutDto, email);

        Order order = checkoutMapper.toOrder(checkoutDto);
        Order savedOrder = orderRepository.save(order);
        invoiceService.createInvoice(savedOrder.getId());
        Long newReservationNumber = reservationRepository.findMaxReservationNumber() + 1;

        Long performanceId = checkoutDto.getReservationInfo().getPerformanceId();

        Long seatId = checkoutDto.getSingleSeatId();

        if (! reservationRepository.existsByNumber(checkoutDto.getReservationInfo().getReservationNumber())) {
            throw new NotFoundException("There is no reservation with given Performance and Seat");
        }
        reservationRepository.updateSingleReservationToBought(ReservationStatus.BOUGHT, savedOrder.getId(), newReservationNumber, seatId, email, performanceId);

        emailService.sendOrderConfirmationEmail(savedOrder);
        return savedOrder.getId();
    }

    @Override
    public void cancelOrder(long orderId) {
        LOGGER.debug("Cancelling order {}", orderId);
        reservationRepository.updateReservationStatusByOrderId(orderId);
        invoiceService.createInvoice(orderId);
        emailService.sendOrderCancellationEmail(orderId);
    }
}

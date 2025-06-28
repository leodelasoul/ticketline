package at.ac.tuwien.sepr.groupphase.backend.unittest.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.CheckoutDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReservationInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SeatWithReservationIdDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.mapping.CheckoutMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.OrderService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock
  private ReservationRepository reservationRepository;
  @Mock
  private SeatRepository seatRepository;
  @Mock
  private PriceRepository priceRepository;
  @Mock
  private CheckoutMapper checkoutMapper;
  @Mock
  private OrderRepository orderRepository;
  @Mock
  private InvoiceService invoiceService;
  @Mock
  private IEmailService emailService;

  @InjectMocks
  private OrderService checkoutService;

  private ReservationInfoDto reservationInfoDto;

  @BeforeEach
  void setup() {
    SeatWithReservationIdDto seat = new SeatWithReservationIdDto();
    seat.setSeatId(1L);
    seat.setSectorName("A");

    reservationInfoDto = new ReservationInfoDto();
    reservationInfoDto.setPerformanceId(100L);
    reservationInfoDto.setReservationNumber(42L);
    reservationInfoDto.setSeats(List.of(seat));
  }

  @Test
  void getPrice_shouldReturnCorrectSeatPrices() {
    Sector sector = new Sector();
    sector.setId(10L);
    Seat seat = new Seat();
    seat.setId(1L);
    seat.setSector(sector);

    List<Seat> seatList = List.of(seat);

    when(seatRepository.findSeatIdToSectorId(
      List.of("A"), List.of(1L)
    )).thenReturn(seatList);

    Price price = new Price();
    price.setPrice(99.99f);
    price.setSector(sector);

    when(priceRepository.findBySectorIdAndPerformanceID(
      eq(List.of(10L)),
      eq(100L)
    )).thenReturn(List.of(price));

    Map<Long, Float> result = checkoutService.getPrice(reservationInfoDto);
    assertEquals(1, result.size());
    assertEquals(99.99f, result.get(1L));
  }


  @Test
  void getPrice_setsZeroForSeatsWithNoMatchingPrice() {
    Sector sector1 = new Sector();
    sector1.setId(10L);
    Seat seat1 = new Seat();
    seat1.setId(1L);
    seat1.setSector(sector1);

    Sector sector2 = new Sector();
    sector2.setId(20L);
    Seat seat2 = new Seat();
    seat2.setId(2L);
    seat2.setSector(sector2);

    List<Seat> seatList = List.of(seat1, seat2);

    when(seatRepository.findSeatIdToSectorId(List.of("A"), List.of(1L)))
      .thenReturn(seatList);

    when(priceRepository.findBySectorIdAndPerformanceID(
      eq(List.of(10L, 20L)), eq(100L)
    )).thenReturn(List.of());

    Map<Long, Float> result = checkoutService.getPrice(reservationInfoDto);

    assertEquals(2, result.size());
    assertEquals(0.0f, result.get(1L));
    assertEquals(0.0f, result.get(2L));
  }

  @Test
  void buyReservedTickets_savesOrderAndMarksReservationsAsBought() {
    CheckoutDto checkoutDto = new CheckoutDto();
    checkoutDto.setReservationInfo(reservationInfoDto);
    String email = "user@example.com";

    Order unmappedOrder = new Order();
    Order savedOrder = new Order();
    savedOrder.setId(1000L);

    when(checkoutMapper.toOrder(checkoutDto)).thenReturn(unmappedOrder);
    when(orderRepository.save(unmappedOrder)).thenReturn(savedOrder);
    when(reservationRepository.existsByNumber(reservationInfoDto.getReservationNumber())).thenReturn(true);


    Long result = checkoutService.buyReservedTickets(checkoutDto, email);

    assertEquals(1000L, result, "Should return the saved order's ID");
    verify(checkoutMapper, times(1)).toOrder(checkoutDto);
    verify(orderRepository, times(1)).save(unmappedOrder);
    verify(invoiceService, times(1)).createInvoice(1000L);
    verify(reservationRepository, times(1))
      .updateReservationToBought(ReservationStatus.BOUGHT, 1000L, 42L, email);
    verify(emailService, times(1)).sendOrderConfirmationEmail(savedOrder);
  }

  @Test
  void buySingleTicket_savesOrderAndUpdatesOnlyTargetReservation() {
    CheckoutDto checkoutDto = new CheckoutDto();
    checkoutDto.setReservationInfo(reservationInfoDto);
    checkoutDto.setSingleSeatId(7L);
    String email = "user@example.com";

    Order unmappedOrder = new Order();
    Order savedOrder   = new Order();
    savedOrder.setId(2000L);

    when(checkoutMapper.toOrder(checkoutDto)).thenReturn(unmappedOrder);
    when(orderRepository.save(unmappedOrder)).thenReturn(savedOrder);
    when(reservationRepository.findMaxReservationNumber()).thenReturn(50L);
    when(reservationRepository.existsByNumber(reservationInfoDto.getReservationNumber())).thenReturn(true);

    Long result = checkoutService.buySingleTicket(checkoutDto, email);

    assertEquals(2000L, result, "Should return the saved order's ID");

    verify(checkoutMapper).toOrder(checkoutDto);
    verify(orderRepository).save(unmappedOrder);
    verify(invoiceService).createInvoice(2000L);
    verify(emailService, times(1)).sendOrderConfirmationEmail(savedOrder);

    verify(reservationRepository).updateSingleReservationToBought(
      ReservationStatus.BOUGHT,
      2000L,
      51L,
      7L,
      email,
      reservationInfoDto.getPerformanceId()
    );
  }
}

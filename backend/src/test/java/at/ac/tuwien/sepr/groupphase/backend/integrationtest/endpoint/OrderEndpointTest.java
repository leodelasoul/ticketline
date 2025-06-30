package at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.entity.Order;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.junit.jupiter.api.Order(10)
public class OrderEndpointTest extends BaseIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private ReservationRepository reservationRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PerformanceRepository performanceRepository;

  @Autowired
  private SeatRepository seatRepository;

  @MockitoBean
  IEmailService emailService;

  private static final String TEST_EMAIL = "AdminLastname0@test.com";
  private static final Long TEST_RES_NUMBER = 1L;
  private static final Long TEST_RES_NUMBER2 = 4L;
  private static final Long TEST_PERF_ID = 1L;
  private static final Long TEST_SEAT_ID = 1L;
  private static final String OTHER_EMAIL = "other.user@test.com";
  private static final Long OTHER_RES_NUMBER = 999L;

  private void insertPickupReservation(Long number, String email, Long perfId, Long seatId) {
    var user = userRepository.findByEmail(email);
    if (user == null) {
      throw new IllegalStateException("User not found");
    }
    var perf = performanceRepository.findById(perfId)
      .orElseThrow(() -> new IllegalStateException("Test-Performance not found"));
    var seat = seatRepository.findById(seatId)
      .orElseThrow(() -> new IllegalStateException("Test-Seat not found"));

    Reservation r = new Reservation();
    r.setNumber(number);
    r.setUser(user);
    r.setPerformance(perf);
    r.setSeat(seat);
    r.setStatus(ReservationStatus.PICKUP);
    r.setDate(LocalDateTime.now());
    reservationRepository.save(r);
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = TEST_EMAIL)
  void getPriceForSeats_returnsCorrectPrices() throws Exception {
    String jsonBody = """
      {
        "performanceId": 1,
        "seats": [
          {
            "seatId": 28,
            "sectorName": "Sector 1"
          }
        ]
      }
      """;

    mockMvc.perform(post("/api/v1/order/getPriceForSeats")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonBody))
      .andExpect(status().isOk())
      .andExpect(content().contentType(MediaType.APPLICATION_JSON))
      .andExpect(jsonPath("$.28").value(org.hamcrest.Matchers.greaterThan(0.0)));
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = TEST_EMAIL)
  void createCheckoutFromReservation_withValidReservation_returnsOrderIdAndMarksAsBought() throws Exception {
    insertPickupReservation(TEST_RES_NUMBER, TEST_EMAIL, TEST_PERF_ID, TEST_SEAT_ID);

    String jsonBody = """
      {
         "firstName": "Admin",
         "lastName": "Lastname 0",
         "email": "AdminLastname0@test.com",
         "country": "Österreich",
         "city": "Vienna",
         "postalCode": "1230",
         "phoneNumber": "042754040000",
         "address": "Street 1",
         "reservationInfo": {
           "reservationNumber": 1,
           "performanceId": 1,
           "seats": [
             {
               "reservationId": 26,
               "seatId": 1,
               "columnNumber": 1,
               "rowNumber": 1,
               "seatType": "STANDING",
               "sectorName": "Sector 0"
             }
           ]
         }
       }
      """;

    String response = mockMvc.perform(post("/api/v1/order/createCheckout")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonBody))
      .andExpect(status().isOk())
      .andExpect(content().string(matchesPattern("\\d+")))
      .andReturn()
      .getResponse()
      .getContentAsString();



    Long orderId = Long.parseLong(response);
    assertNotNull(orderId, "Order-ID cannot be null");



    var orderOpt = orderRepository.findById(orderId);
    assertTrue(orderOpt.isPresent(), "Order has to be in the DB");
    verify(emailService, times(1)).sendOrderConfirmationEmail(orderOpt.get());

    List<Long> reservationNumbers = new ArrayList<>();
    reservationNumbers.add(1L);
    List<?> reservations = reservationRepository.findAllByUserEmailAndReservationNumber("AdminLastname0@test.com", reservationNumbers);

    assertFalse(reservations.isEmpty(), "Reservations have to be in the DB");
    assertTrue(
      reservationRepository.findAllByUserEmailAndReservationNumber("AdminLastname0@test.com", reservationNumbers)
        .stream()
        .allMatch(r -> {
          try {
            return ((Object)r).getClass()
              .getMethod("getStatus")
              .invoke(r) == ReservationStatus.BOUGHT;
          } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
          } catch (InvocationTargetException e) {
            throw new RuntimeException(e);
          } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
          }
        }),
      "All reservations have to have the status 'bought'"
    );
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = "AdminLastname0@test.com")
  void createCheckoutFromReservation_savesOrderAndUpdatesReservationStatusToBought() throws Exception {
    insertPickupReservation(TEST_RES_NUMBER2, "AdminLastname0@test.com", 2L, 51L);

    String jsonBody = """
      {
         "firstName": "Admin",
         "lastName": "Lastname 0",
         "email": "AdminLastname13@test.com",
         "country": "Österreich",
         "city": "Vienna",
         "postalCode": "1230",
         "phoneNumber": "042754040000",
         "address": "Street 1",
         "reservationInfo": {
           "reservationNumber": 4,
           "performanceId": 2,
           "seats": [
             {
               "reservationId": 25,
               "seatId": 51,
               "columnNumber": 1,
               "rowNumber": 1,
               "seatType": "STANDING",
               "sectorName": "Sector 0"
             }
           ]
         }
       }
      """;

    String response = mockMvc.perform(post("/api/v1/order/createCheckout")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonBody))
      .andExpect(status().isOk())
      .andExpect(content().string(matchesPattern("\\d+")))
      .andReturn()
      .getResponse()
      .getContentAsString();

    Long orderId = Long.parseLong(response);
    assertNotNull(orderId);

    System.out.println(orderId);
    Order saved = orderRepository.findById(orderId).orElseThrow();
    verify(emailService, times(1)).sendOrderConfirmationEmail(saved);
    assertEquals("Admin",saved.getFirstName());
    assertEquals("Lastname 0",saved.getLastName());
    assertEquals("Österreich",saved.getCountry());
    assertEquals("Vienna",saved.getCity());
    assertEquals("1230",saved.getZipCode());
    assertEquals("Street 1",saved.getStreet());
    assertEquals("AdminLastname13@test.com",saved.getEmail());

    List<Reservation> updated = reservationRepository.findReservationsByOrderId(orderId);
    assertFalse(updated.isEmpty());
    assertEquals(3, updated.size()); //because already 2 exisits in the test data
    Reservation r = updated.getFirst();
    assertEquals(ReservationStatus.BOUGHT, r.getStatus());
    assertEquals(orderId, r.getOrder().getId());
    assertEquals(TEST_RES_NUMBER2, r.getNumber());
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = TEST_EMAIL)
  void createCheckoutSingleTicket_updatesOnlySelectedReservation_othersRemainPickup() throws Exception {
    insertPickupReservation(TEST_RES_NUMBER, TEST_EMAIL, TEST_PERF_ID, TEST_SEAT_ID);
    Long otherSeat = 3L;
    insertPickupReservation(TEST_RES_NUMBER, TEST_EMAIL, TEST_PERF_ID, otherSeat);

    String jsonBody = """
      {
         "firstName": "Solo",
         "lastName": "Buyer",
         "email": "AdminLastname0@test.com",
         "country": "Austria",
         "city": "Vienna",
         "postalCode": "1234",
         "phoneNumber": "0666123456",
         "address": "One Street",
         "reservationInfo": {
           "reservationNumber": 1,
           "performanceId": 1,
           "seats": []
         },
         "singleSeatId": 3
       }
    """;
    String response = mockMvc.perform(post("/api/v1/order/createCheckoutSingleTicket")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonBody))
      .andExpect(status().isOk())
      .andExpect(content().string(matchesPattern("\\d+")))
      .andReturn().getResponse().getContentAsString();
    Long orderId = Long.parseLong(response);
    assertNotNull(orderId);
    Order order = orderRepository.findById(orderId).orElseThrow();
    verify(emailService, times(1)).sendOrderConfirmationEmail(order);

    List<Reservation> all = reservationRepository.findAll().stream()
      .filter(r -> r.getUser().getEmail().equals(TEST_EMAIL))
      .toList();

    assertTrue(all.stream().anyMatch(r -> r.getStatus() == ReservationStatus.BOUGHT),
      "At least one new reservation must be BOUGHT");
    assertTrue(all.stream().anyMatch(r -> r.getStatus() == ReservationStatus.PICKUP),
      "At least one original reservation must remain PICKUP");
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = TEST_EMAIL)
  void createCheckoutSingleTicket_withValidSeat_returnsOrderId() throws Exception {
    insertPickupReservation(TEST_RES_NUMBER, TEST_EMAIL, TEST_PERF_ID, TEST_SEAT_ID);

    String jsonBody = """
      {
         "firstName": "Tester",
         "lastName": "One",
         "email": "AdminLastname0@test.com",
         "country": "Testland",
         "city": "Testville",
         "postalCode": "0000",
         "phoneNumber": "0000000000000000",
         "address": "Test St 1",
         "reservationInfo": {
           "reservationNumber": 1,
           "performanceId": 1,
           "seats": []
         },
         "singleSeatId": 1
       }
      """;

    String response = mockMvc.perform(post("/api/v1/order/createCheckoutSingleTicket")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonBody))
      .andExpect(status().isOk())
      .andExpect(content().string(matchesPattern("\\d+")))
        .andReturn().getResponse().getContentAsString();
    Long orderId = Long.parseLong(response);
    assertNotNull(orderId);
    Order order = orderRepository.findById(orderId).orElseThrow();
    verify(emailService, times(1)).sendOrderConfirmationEmail(order);
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = OTHER_EMAIL)
  void createCheckoutSingleTicket_whenSeatNotOwned_returnsForbidden() throws Exception {
    String jsonBody = """
      {
         "firstName": "FirstName",
         "lastName": "LastName",
         "email": "other.user@test.com",
         "country": "Nowhere",
         "city": "Nocity",
         "postalCode": "9999",
         "phoneNumber": "0000000000000000",
         "address": "No St",
         "reservationInfo": {
           "reservationNumber": 4,
           "performanceId": 1,
           "seats": []
         },
         "singleSeatId": 1
       }
      """;

    mockMvc.perform(post("/api/v1/order/createCheckoutSingleTicket")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonBody))
      .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = {"USER"}, username = OTHER_EMAIL)
  void createCheckoutSingleTicket_whenReservationDoesNotExist_returnsNotFound() throws Exception {
    String jsonBody = """
      {
         "firstName": "FirstName",
         "lastName": "LastName",
         "email": "other.user@test.com",
         "country": "Nowhere",
         "city": "Nocity",
         "postalCode": "9999",
         "phoneNumber": "0000000000000000",
         "address": "No St",
         "reservationInfo": {
           "reservationNumber": 999,
           "performanceId": 1,
           "seats": []
         },
         "singleSeatId": 1
       }
      """;

    mockMvc.perform(post("/api/v1/order/createCheckoutSingleTicket")
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonBody))
        .andExpect(status().isNotFound());
  }

  @Test
  void checkoutEndpoints_whenNotAuthenticated_returnForbidden() throws Exception {
    String any = """
            { "performanceId": 40, "seats":[{"seatId":4801,"sectorName":"Sector 0"}] }
            """;
    mockMvc.perform(post("/api/v1/order/getPriceForSeats")
        .contentType(MediaType.APPLICATION_JSON)
        .content(any))
      .andExpect(status().isForbidden());
    mockMvc.perform(post("/api/v1/order/createCheckout")
        .contentType(MediaType.APPLICATION_JSON)
        .content(any))
      .andExpect(status().isForbidden());
    mockMvc.perform(post("/api/v1/order/createCheckoutSingleTicket")
        .contentType(MediaType.APPLICATION_JSON)
        .content(any))
      .andExpect(status().isForbidden());
  }

  @Test
  @Transactional
  @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname0@test.com")
  void userCancelsOwnOrderReturnsNoContent() throws Exception {
    mockMvc.perform(delete("/api/v1/order/1"))
        .andExpect(status().isNoContent());
    verify(emailService, times(1)).sendOrderCancellationEmail(1);
  }

  @Test
  @WithMockUser(roles = {"USER", "ADMIN"}, username = "AdminLastname0@test.com")
  void userCancelsSomeoneElseOrderReturnsForbidden() throws Exception {
    mockMvc.perform(delete("/api/v1/order/10"))
        .andExpect(status().isForbidden());
  }
}

package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Artist;
import at.ac.tuwien.sepr.groupphase.backend.entity.Event;
import at.ac.tuwien.sepr.groupphase.backend.entity.Invoice;
import at.ac.tuwien.sepr.groupphase.backend.entity.News;
import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.entity.Price;
import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Seat;
import at.ac.tuwien.sepr.groupphase.backend.entity.Sector;
import at.ac.tuwien.sepr.groupphase.backend.entity.SeenNews;
import at.ac.tuwien.sepr.groupphase.backend.entity.Stage;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.entity.Venue;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.BaseIntegrationTest;
import at.ac.tuwien.sepr.groupphase.backend.repository.ArtistRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.EventRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.InvoiceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PriceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SectorRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.StageRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VenueRepository;
import org.assertj.core.api.AssertionsForInterfaceTypes;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Order(1)
public class DataGenerationTests extends BaseIntegrationTest {
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private InvoiceRepository invoiceRepository;
    @Autowired
    private NewsRepository newsRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private PriceRepository priceRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private SectorRepository sectorRepository;
    @Autowired
    private SeenNewsRepository seenNewsRepository;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private VenueRepository venueRepository;

    @Test
    void getAllGeneratedArtists() {
        List<Artist> artists = artistRepository.findAll();
        assertThat(artists).hasSize(63);
    }

    @Test
    void getAllGeneratedEvents() {
        List<Event> events = eventRepository.findAll();
        assertThat(events).hasSize(61);
    }

    @Test
    void getAllGeneratedInvoices() {
        List<Invoice> invoices = invoiceRepository.findAll();
        assertThat(invoices).hasSize(450);
    }

    @Test
    void getAllGeneratedNews() {
        List<News> news = newsRepository.findAll();
        assertThat(news).hasSize(30);
    }

    @Test
    void getAllGeneratedOrders() {
        List<at.ac.tuwien.sepr.groupphase.backend.entity.Order> orders = orderRepository.findAll();
        assertThat(orders).hasSize(300);
    }

    @Test
    void getAllGeneratedPerformances() {
        List<Performance> performances = performanceRepository.findAll();
        assertThat(performances).hasSize(203);
    }

    @Test
    void getAllGeneratedPrices() {
        List<Price> prices = priceRepository.findAll();
        assertThat(prices).hasSize(884);
    }

    @Test
    void getAllGeneratedReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        assertThat(reservations).hasSize(1800);
    }

    @Test
    void getAllGeneratedSeats() {
        List<Seat> seats = seatRepository.findAll();
        assertThat(seats).hasSize(12050);
    }

    @Test
    void getAllGeneratedSectors() {
        List<Sector> sectors = sectorRepository.findAll();
        assertThat(sectors).hasSize(12);
    }

    @Test
    void getAllGeneratedSeenNews() {
        List<SeenNews> seenNews = seenNewsRepository.findAll();
        assertThat(seenNews).hasSize(10);
    }

    @Test
    void getAllGeneratedStages() {
        List<Stage> orders = stageRepository.findAll();
        AssertionsForInterfaceTypes.assertThat(orders).hasSize(61);
    }

    @Test
    void getAllGeneratedUsers() {
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(1001);
    }

    @Test
    void getAllGeneratedVenues() {
        List<Venue> venues = venueRepository.findAll();
        assertThat(venues).hasSize(26);
    }
}

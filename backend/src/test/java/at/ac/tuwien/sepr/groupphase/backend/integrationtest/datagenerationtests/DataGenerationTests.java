package at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests;

import static org.assertj.core.api.Assertions.assertThat;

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
import java.util.List;
import org.assertj.core.api.AssertionsForInterfaceTypes;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Order(1)
public class DataGenerationTests extends BaseIntegrationTest {
    @Autowired
    private ArtistRepository artistRepository;

    @Test
    void getAllGeneratedArtists() {
        List<Artist> artists = artistRepository.findAll();
        assertThat(artists).hasSize(60);
    }

    @Autowired
    private EventRepository eventRepository;

    @Test
    void getAllGeneratedEvents() {
        List<Event> events = eventRepository.findAll();
        assertThat(events).hasSize(60);
    }

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Test
    void getAllGeneratedInvoices() {
        List<Invoice> invoices = invoiceRepository.findAll();
        assertThat(invoices).hasSize(400);
    }

    @Autowired
    private NewsRepository newsRepository;

    @Test
    void getAllGeneratedNews() {
        List<News> news = newsRepository.findAll();
        assertThat(news).hasSize(30);
    }

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void getAllGeneratedOrders() {
        List<at.ac.tuwien.sepr.groupphase.backend.entity.Order> orders = orderRepository.findAll();
        assertThat(orders).hasSize(300);
    }

    @Autowired
    private PerformanceRepository performanceRepository;

    @Test
    void getAllGeneratedPerformances() {
        List<Performance> performances = performanceRepository.findAll();
        assertThat(performances).hasSize(200);
    }

    @Autowired
    private PriceRepository priceRepository;

    @Test
    void getAllGeneratedPrices() {
        List<Price> prices = priceRepository.findAll();
        assertThat(prices).hasSize(1791);
    }

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    void getAllGeneratedReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        assertThat(reservations).hasSize(1800);
    }

    @Autowired
    private SeatRepository seatRepository;

    @Test
    void getAllGeneratedSeats() {
        List<Seat> seats = seatRepository.findAll();
        assertThat(seats).hasSize(12000);
    }

    @Autowired
    private SectorRepository sectorRepository;

    @Test
    void getAllGeneratedSectors() {
        List<Sector> sectors = sectorRepository.findAll();
        assertThat(sectors).hasSize(10);
    }

    @Autowired
    private SeenNewsRepository seenNewsRepository;

    @Test
    void getAllGeneratedSeenNews() {
        List<SeenNews> seenNews = seenNewsRepository.findAll();
        assertThat(seenNews).hasSize(10);
    }

    @Autowired
    private StageRepository stageRepository;

    @Test
    void getAllGeneratedStages() {
        List<Stage> orders = stageRepository.findAll();
        AssertionsForInterfaceTypes.assertThat(orders).hasSize(60);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void getAllGeneratedUsers() {
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(1000);
    }

    @Autowired
    private VenueRepository venueRepository;


    @Test
    void getAllGeneratedVenues() {
        List<Venue> venues = venueRepository.findAll();
        assertThat(venues).hasSize(25);
    }
}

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
        assertThat(artistRepository.count()).isEqualTo(63);
    }

    @Test
    void getAllGeneratedEvents() {
        assertThat(eventRepository.count()).isEqualTo(61);
    }

    @Test
    void getAllGeneratedInvoices() {
        assertThat(invoiceRepository.count()).isEqualTo(450);
    }

    @Test
    void getAllGeneratedNews() {
        assertThat(newsRepository.count()).isEqualTo(30);
    }

    @Test
    void getAllGeneratedOrders() {
        assertThat(orderRepository.count()).isEqualTo(300);
    }

    @Test
    void getAllGeneratedPerformances() {
        assertThat(performanceRepository.count()).isEqualTo(243);
    }

    @Test
    void getAllGeneratedPrices() {
        assertThat(priceRepository.count()).isEqualTo(722);
    }

    @Test
    void getAllGeneratedReservations() {
        assertThat(reservationRepository.count()).isEqualTo(1440);
    }

    @Test
    void getAllGeneratedSeats() {
        assertThat(seatRepository.count()).isEqualTo(3050);
    }

    @Test
    void getAllGeneratedSectors() {
        assertThat(sectorRepository.count()).isEqualTo(6);
    }

    @Test
    void getAllGeneratedSeenNews() {
        assertThat(seenNewsRepository.count()).isEqualTo(10);
    }

    @Test
    void getAllGeneratedStages() {
        assertThat(stageRepository.count()).isEqualTo(31);
    }

    @Test
    void getAllGeneratedUsers() {
        assertThat(userRepository.count()).isEqualTo(1001);
    }

    @Test
    void getAllGeneratedVenues() {
        assertThat(venueRepository.count()).isEqualTo(31);
    }
}

package at.ac.tuwien.sepr.groupphase.backend.datagenerator;

import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.ArtistDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.EventDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.InvoiceDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.NewsDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.OrderDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.PerformanceDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.PresentationDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.PriceDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.ReservationDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.SeatDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.SectorDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.SeenNewsDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.StageDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.UserDataGenerator;
import at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators.VenueDataGenerator;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Generates Example Data for profile "generateData".
 */
@Profile("generateData")
@Component
public class DataGenerator {
    private final SectorDataGenerator sectorDataGenerator;
    private final OrderDataGenerator orderDataGenerator;
    private final VenueDataGenerator venueDataGenerator;
    private final StageDataGenerator stageDataGenerator;
    private final InvoiceDataGenerator invoiceDataGenerator;
    private final EventDataGenerator eventDataGenerator;
    private final NewsDataGenerator newsDataGenerator;
    private final PerformanceDataGenerator performanceDataGenerator;
    private final SeatDataGenerator seatDataGenerator;
    private final SeenNewsDataGenerator seenNewsDataGenerator;
    private final PriceDataGenerator priceDataGenerator;
    private final ReservationDataGenerator reservationDataGenerator;
    private final UserDataGenerator userDataGenerator;
    private final ArtistDataGenerator artistDataGenerator;
    private final PresentationDataGenerator presentationDataGenerator;
    public boolean dataGenerated = false;

    @Autowired
    public DataGenerator(UserDataGenerator userDataGenerator, ArtistDataGenerator artistDataGenerator,
                         SectorDataGenerator sectorDataGenerator, OrderDataGenerator orderDataGenerator,
                         VenueDataGenerator venueDataGenerator, StageDataGenerator stageDataGenerator,
                         InvoiceDataGenerator invoiceDataGenerator, EventDataGenerator eventDataGenerator,
                         NewsDataGenerator newsDataGenerator, PerformanceDataGenerator performanceDataGenerator,
                         SeatDataGenerator seatDataGenerator, SeenNewsDataGenerator seenNewsDataGenerator,
                         PriceDataGenerator priceDataGenerator, ReservationDataGenerator reservationDataGenerator, PresentationDataGenerator presentationDataGenerator) {
        this.userDataGenerator = userDataGenerator;
        this.artistDataGenerator = artistDataGenerator;
        this.sectorDataGenerator = sectorDataGenerator;
        this.orderDataGenerator = orderDataGenerator;
        this.venueDataGenerator = venueDataGenerator;
        this.stageDataGenerator = stageDataGenerator;
        this.invoiceDataGenerator = invoiceDataGenerator;
        this.eventDataGenerator = eventDataGenerator;
        this.newsDataGenerator = newsDataGenerator;
        this.performanceDataGenerator = performanceDataGenerator;
        this.seatDataGenerator = seatDataGenerator;
        this.seenNewsDataGenerator = seenNewsDataGenerator;
        this.priceDataGenerator = priceDataGenerator;
        this.reservationDataGenerator = reservationDataGenerator;
        this.presentationDataGenerator = presentationDataGenerator;
    }


    @PostConstruct
    public void generateData() {
        if (dataGenerated) {
            return;
        }
        synchronized (DataGenerator.class) {
            if (dataGenerated) {
                return;
            }

            //Loading Entities without Foreign Keys
            userDataGenerator.generateData();
            artistDataGenerator.generateData();
            sectorDataGenerator.generateData();
            orderDataGenerator.generateData();
            venueDataGenerator.generateData();
            //Loading Entities with Foreign Keys (First layer)
            stageDataGenerator.generateData();
            eventDataGenerator.generateData();
            //Loading Entities with Foreign Keys (Second layer)
            newsDataGenerator.generateData();
            performanceDataGenerator.generateData();
            seatDataGenerator.generateData();
            //Loading Entities with Foreign Keys (Third layer)
            seenNewsDataGenerator.generateData();
            priceDataGenerator.generateData();
            reservationDataGenerator.generateData();
            //Loading Invoices with cancellation Invoices based on orders and reservations
            invoiceDataGenerator.generateData();
            //Generating nicer, readable data for presentation
            presentationDataGenerator.generateData();
            dataGenerated = true;
        }
    }
}
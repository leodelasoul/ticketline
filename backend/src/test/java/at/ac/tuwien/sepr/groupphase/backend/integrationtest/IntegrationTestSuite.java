package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.CheckoutEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.customvalidatorstest.PerformanceValidatorsTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.customvalidatorstest.ReservationValidatorsTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.customvalidatorstest.SeatValidatorsTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.datagenerationtests.DataGenerationTests;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.EventEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.InvoiceEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.LoginEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.NewsEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.OrderEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.PerformanceEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.StageEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.TicketEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.UserEndpointTest;
import at.ac.tuwien.sepr.groupphase.backend.integrationtest.endpoint.VenueEndpointTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;


@Suite
@SelectClasses({
    DataGenerationTests.class,
    PerformanceValidatorsTest.class,
    ReservationValidatorsTest.class,
    SeatValidatorsTest.class,
    LoginEndpointTest.class,
    UserEndpointTest.class,
    EventEndpointTest.class,
    PerformanceEndpointTest.class,
    NewsEndpointTest.class,
    VenueEndpointTest.class,
    StageEndpointTest.class,
    InvoiceEndpointTest.class,
    OrderEndpointTest.class,
    TicketEndpointTest.class,
    HealthTest.class,
    SecurityTest.class,
    CheckoutEndpoint.class
})

public class IntegrationTestSuite {
}

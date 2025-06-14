package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Class for data generation for Reservation.
 */
@Component
public class ReservationDataGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final int NUMBER_OF_RESERVATIONS_TO_GENERATE = 1539;
    private final ReservationRepository reservationRepository;
    private final SeatRepository seatRepository;
    private final PerformanceRepository performanceRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public ReservationDataGenerator(ReservationRepository reservationRepository, SeatRepository seatRepository, PerformanceRepository performanceRepository, UserRepository userRepository, OrderRepository orderRepository) {
        this.reservationRepository = reservationRepository;
        this.seatRepository = seatRepository;
        this.performanceRepository = performanceRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Generates Test Data and inserts it in persistent Database for corresponding Entity, when no data already exist.
     */
    public void generateData() {
        if (reservationRepository.count() > 0) {
            LOGGER.info("Reservations already generated");
        } else {
            List<Reservation> reservations = generateReservations();
            LOGGER.info("Successfully generated {} reservations", reservations.size());
        }
    }

    private List<Reservation> generateReservations() {
        List<Reservation> reservations = new ArrayList<>();
        int multiplier = 1;
        try {
            LOGGER.info("generating {} reservation entries", NUMBER_OF_RESERVATIONS_TO_GENERATE);
            int selector = ReservationStatus.values().length;
            int counterOrder = 1;
            int counter = 1;
            for (int i = 0; i < performanceRepository.count(); i++) {
                for (int j = 0; j < selector * multiplier; j++) {
                    for (int k = 0; k < 3; k++) {
                        Reservation.ReservationBuilder reservationBuild = Reservation.builder()
                            .number((long) counter)
                            .status(ReservationStatus.values()[(j / multiplier)])
                            .user(userRepository.findUserById((i / 3L) + 1))
                            .performance(performanceRepository.findPerformanceById((long) (i + 1)))
                            .date(LocalDateTime.of(2024, 6, 1, 15, 15, 15).minusHours(j).minusWeeks(i));
                        if (ReservationStatus.values()[j / multiplier] == ReservationStatus.PICKUP) {
                            reservationBuild.order(null);
                        } else if (ReservationStatus.values()[j / multiplier] == ReservationStatus.BOUGHT) {
                            reservationBuild.order(orderRepository.findOrderById((long) counterOrder));
                        } else {
                            if (i % 2 == 0 && ReservationStatus.values()[j / multiplier] == ReservationStatus.CANCELLED) {
                                reservationBuild.order(null);
                            } else {
                                reservationBuild.order(orderRepository.findOrderById((long) counterOrder));
                            }
                        }
                        if (i % 57 < 30) {
                            reservationBuild.seat(seatRepository.getReferenceById(((100L * (i % 57) + j * 3L) + k) + 1L));
                        } else if (i % 57 < 45) {
                            reservationBuild.seat(seatRepository.getReferenceById((3000 + ((i % 57) - 30) * 200L + j * 3L + k)));
                        } else {
                            reservationBuild.seat(seatRepository.getReferenceById((6000 + ((i % 57) - 45) * 400L + j * 3L + k)));
                        }
                        Reservation reservation = reservationBuild.build();
                        LOGGER.debug("saving reservation {}", reservation);
                        reservationRepository.save(reservation);
                        reservations.add(reservation);
                    }
                    if ((i % 2 == 1 && ReservationStatus.values()[j / multiplier] == ReservationStatus.CANCELLED) || (ReservationStatus.values()[j / multiplier] == ReservationStatus.BOUGHT)) {
                        counterOrder++;
                    }
                    counter++;
                }
            }

        } catch (Exception e) {
            LOGGER.error("error generating reservations", e);
        }
        return reservations;
    }
}


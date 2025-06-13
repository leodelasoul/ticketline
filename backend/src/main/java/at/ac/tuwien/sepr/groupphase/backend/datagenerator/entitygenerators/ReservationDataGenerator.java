package at.ac.tuwien.sepr.groupphase.backend.datagenerator.entitygenerators;

import at.ac.tuwien.sepr.groupphase.backend.entity.Reservation;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.OrderRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.PerformanceRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeatRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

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
        try {
            LOGGER.info("generating {} reservation entries", NUMBER_OF_RESERVATIONS_TO_GENERATE);
            int selector = ReservationStatus.values().length;
            int counter = 1;
            for (int i = 0; i < 57; i++) {
                for (int j = 0; j < NUMBER_OF_RESERVATIONS_TO_GENERATE / 57; j++) {
                    Reservation.ReservationBuilder reservationBuild = Reservation.builder()
                        .number((long) counter)
                        .status(ReservationStatus.values()[j % selector])
                        .user(userRepository.getReferenceById((j / 2) + 1L))
                        .performance(performanceRepository.getReferenceById(i + 1L))
                        .date(LocalDateTime.of(2024, 6, 1, 15, 15, 15).plusDays(j));
                    if (i < 30) {
                        reservationBuild.seat(seatRepository.getReferenceById((100 * i + j * 3 / 2) + 1L));
                    } else if (i < 45) {
                        reservationBuild.seat(seatRepository.getReferenceById((3000 + (i - 30) * 200 + j * 3 / 2) + 1L));
                    } else {
                        reservationBuild.seat(seatRepository.getReferenceById((6000 + (i - 45) * 400 + j * 3 / 2) + 1L));
                    }
                    if (j % selector == 0) {
                        reservationBuild.order(null);
                    } else if (j % selector == 1) {
                        long index = counter % 200;
                        if (index == 0) {
                            index++;
                        }
                        reservationBuild.order(orderRepository.getReferenceById(index));
                        reservationBuild.user(userRepository.getReferenceById(index));
                    } else {
                        reservationBuild.order(orderRepository.getReferenceById(counter % 200 + 200L));
                        reservationBuild.user(userRepository.getReferenceById(counter % 200 + 200L));
                    }

                    Reservation reservation = reservationBuild.build();
                    LOGGER.debug("saving reservation {}", reservation);
                    reservationRepository.save(reservation);
                    reservations.add(reservation);
                    counter++;
                }
            }

        } catch (Exception e) {
            LOGGER.error("error generating reservations", e);
        }
        return reservations;
    }
}


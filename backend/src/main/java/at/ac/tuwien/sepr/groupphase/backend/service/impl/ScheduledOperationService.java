package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IScheduledOperationsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.lang.invoke.MethodHandles;

@Service
public class ScheduledOperationService implements IScheduledOperationsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public ScheduledOperationService(ReservationRepository reservationRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void deletePastPendingReservations(long reservationNumber) {
        LOGGER.info("Scheduled deleting of pending reservations with number {}", reservationNumber);
        reservationRepository.deleteByNumberAndStatus(reservationNumber, ReservationStatus.PENDING);
    }

    @Override
    @Transactional
    public void deletePickupReservations(Performance performance) {
        LOGGER.info("Scheduled deleting of pickup reservations for performance {}", performance.getId());
        reservationRepository.deleteByStatusAndPerformance(ReservationStatus.PICKUP, performance);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId) {
        LOGGER.info("Scheduled Unblocking of admin with id {}", userId);
        userRepository.unblockUser(userId);
    }

    @Override
    @Transactional
    public void deleteAllPendingReservations() {
        LOGGER.info("Deleting all past Pending reservations");
        reservationRepository.deleteReservationsByStatus(ReservationStatus.PENDING);
    }
}

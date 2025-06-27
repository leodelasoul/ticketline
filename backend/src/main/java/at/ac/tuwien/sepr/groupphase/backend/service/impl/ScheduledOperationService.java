package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IScheduledOperationsService;
import java.lang.invoke.MethodHandles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduledOperationService implements IScheduledOperationsService {
    private final ReservationRepository reservationRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final UserRepository userRepository;

    public ScheduledOperationService(ReservationRepository reservationRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void deletePastPendingReservations(long reservationNumber) {
        LOGGER.debug("Deleting pending reservations");
        reservationRepository.deleteByNumberAndStatus(reservationNumber, ReservationStatus.PENDING);
    }

    @Override
    @Transactional
    public void deletePickupReservations(Performance performance) {
        LOGGER.debug("Deleting pickup reservations");
        reservationRepository.deleteByStatusAndPerformance(ReservationStatus.PICKUP, performance);
    }

    @Override
    @Transactional
    public void unblockUser(Long userId) {
        LOGGER.debug("Unblocking admin");
        userRepository.unblockUser(userId);
    }

    @Override
    @Transactional
    public void deleteAllPendingReservations() {
        LOGGER.debug("Deleting past Pending reservations");
        reservationRepository.deleteReservationsByStatus(ReservationStatus.PENDING);
    }
}

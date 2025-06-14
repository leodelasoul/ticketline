package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReservationCleanupScheduler {

    private final ReservationRepository reservationRepository;
    private static final Logger LOG = LoggerFactory.getLogger(ReservationCleanupScheduler.class);

    public ReservationCleanupScheduler(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Scheduled(cron = "0 * * * * *")
    public void cleanUnboughtReservations() {

        int droppedReservation = reservationRepository.clearUnboughtBefore(LocalDateTime.now().plusMinutes(30));
        LOG.info("Cleaned up {} Unbought Reservations", droppedReservation);
    }



}

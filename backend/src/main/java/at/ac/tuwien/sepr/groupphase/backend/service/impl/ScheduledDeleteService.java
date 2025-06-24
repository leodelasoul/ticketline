package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.IScheduledDeleteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduledDeleteService implements IScheduledDeleteService {
    private final ReservationRepository reservationRepository;
    private static final Logger LOG = LoggerFactory.getLogger(ScheduledDeleteService.class);

    public ScheduledDeleteService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional
    public void deletePendingReservations(long reservationNumber) {
        LOG.debug("Deleting pending reservations");
        reservationRepository.deleteByNumberAndStatus(reservationNumber, ReservationStatus.PENDING);
    }

    @Override
    @Transactional
    public void deletePickupReservations(Performance performance) {
        LOG.debug("Deleting pickup reservations");
        reservationRepository.deleteByStatusAndPerformance(ReservationStatus.PICKUP, performance);
    }
}

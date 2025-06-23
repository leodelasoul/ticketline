package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import java.time.LocalDateTime;

public interface ICleanupSchedulerService {

    /**
     * Creates Scheduled Task to delete Pending reservations at given time with given reservation number.
     *
     * @param runAt time at which Task should be performed
     * @param reservationNumber number of reservation on which Task should be performed
     */
    void schedulePendingReservationDeleteTask(LocalDateTime runAt, long reservationNumber);

    /**
     * Creates Scheduled Task to delete PickUp reservations at given time with given performance.
     *
     * @param runAt time at which Task should be performed
     * @param performance performance for which all pick up reservations should be deleted
     */
    void schedulePickUpReservationDeleteTask(LocalDateTime runAt, Performance performance);
}

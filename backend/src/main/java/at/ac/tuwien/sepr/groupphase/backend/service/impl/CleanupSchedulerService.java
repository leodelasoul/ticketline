package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.service.ICleanupSchedulerService;
import at.ac.tuwien.sepr.groupphase.backend.service.IScheduledDeleteService;
import java.time.ZoneOffset;
import org.springframework.scheduling.TaskScheduler;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class CleanupSchedulerService implements ICleanupSchedulerService {


    private final TaskScheduler taskScheduler;
    private final IScheduledDeleteService scheduledDeleteService;

    public CleanupSchedulerService(TaskScheduler taskScheduler, IScheduledDeleteService scheduledDeleteService) {
        this.taskScheduler = taskScheduler;
        this.scheduledDeleteService = scheduledDeleteService;
    }

    public void schedulePendingReservationDeleteTask(LocalDateTime runAt, long reservationNumber) {
        taskScheduler.schedule(
            () -> scheduledDeleteService.deletePendingReservations(reservationNumber),
            runAt.toInstant(ZoneOffset.of("+02:00")));
    }

    public void schedulePickUpReservationDeleteTask(LocalDateTime runAt, Performance performance) {
        taskScheduler.schedule(
            () -> scheduledDeleteService.deletePickupReservations(performance),
            runAt.toInstant(ZoneOffset.of("+02:00")));
    }
}

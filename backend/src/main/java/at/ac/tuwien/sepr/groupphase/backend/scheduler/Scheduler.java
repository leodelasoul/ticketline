package at.ac.tuwien.sepr.groupphase.backend.scheduler;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;
import at.ac.tuwien.sepr.groupphase.backend.service.IScheduledOperationsService;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.ZoneOffset;


@Component
public class Scheduler {

    private static final String TIMEZONE = "Europe/Berlin";
    private final TaskScheduler taskScheduler;
    private final IScheduledOperationsService scheduledOperationsService;

    @Autowired
    public Scheduler(TaskScheduler taskScheduler, IScheduledOperationsService scheduledOperationsService) {
        this.taskScheduler = taskScheduler;
        this.scheduledOperationsService = scheduledOperationsService;
    }

    /**
     * Schedules a Task, that deletes Reservations with Pending status for given reservation number.
     *
     * @param runAt             Time when a task should be performed
     * @param reservationNumber reservation number for which all reservations with status Pending should be deleted
     */
    public void schedulePendingReservationDeleteTask(LocalDateTime runAt, long reservationNumber) {
        taskScheduler.schedule(
            () -> scheduledOperationsService.deletePastPendingReservations(reservationNumber),
            runAt.atZone(ZoneId.of(TIMEZONE)).toInstant());
    }

    /**
     * Schedules a Task, that deletes Reservations with PickUp status for given performance.
     *
     * @param runAt       Time when a task should be performed
     * @param performance performance for which all reservations with status PickUp should be deleted
     */
    public void schedulePickUpReservationDeleteTask(LocalDateTime runAt, Performance performance) {
        taskScheduler.schedule(
            () -> scheduledOperationsService.deletePickupReservations(performance),
            runAt.atZone(ZoneId.of(TIMEZONE)).toInstant());
    }

    /**
     * Schedules a Task, that unblocks a User with given user id.
     *
     * @param runAt  Time when a task should be performed
     * @param userId id of a user to unblock
     */
    public void scheduleAdminUnblockTask(LocalDateTime runAt, Long userId) {
        taskScheduler.schedule(
            () -> scheduledOperationsService.unblockUser(userId),
            runAt.atZone(ZoneId.of(TIMEZONE)).toInstant());
    }

    /**
     * Clears all the Pending reservations from persistent memory.
     */
    public void startUpClearPendingReservations() {
        scheduledOperationsService.deleteAllPendingReservations();
    }

    /**
     * Clears all Pickup reservations for given performance.
     *
     * @param performance performance for which the pickUp reservations should be cleared
     */
    public void startUpClearPickUpReservations(Performance performance) {
        scheduledOperationsService.deletePickupReservations(performance);
    }


}

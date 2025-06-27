package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;

public interface IScheduledOperationsService {

    /**
     * Deletes all Pending reservations with given reservation number.
     *
     * @param reservationNumber reservation number to filter reservations for deletion by
     */
    void deletePastPendingReservations(long reservationNumber);

    /**
     * Deletes all PickUp reservations with given performance.
     *
     * @param performance performance by which reservations should be deleted
     */
    void deletePickupReservations(Performance performance);

    /**
     * Unblock user with given userId.
     *
     * @param userId an id of a user to unblock
     */
    void unblockUser(Long userId);

    /**
     * Deletes all Pending reservations from persistent memory.
     */
    void deleteAllPendingReservations();
}

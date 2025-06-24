package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.entity.Performance;

public interface IScheduledDeleteService {

    /**
     * Deletes all Pending reservations with given reservation number.
     *
     * @param reservationNumber reservation number to filter reservations for deletion by
     */
    void deletePendingReservations(long reservationNumber);

    /**
     * Deletes all PickUp reservations with given performance.
     *
     * @param performance performance by which reservations should be deleted
     */
    void deletePickupReservations(Performance performance);
}

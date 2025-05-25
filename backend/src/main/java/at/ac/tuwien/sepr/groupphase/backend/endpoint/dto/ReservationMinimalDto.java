package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentStage;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistPerformanceId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSeatId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniquePerformanceSeatWhenActiveStatus;
import jakarta.validation.constraints.NotNull;

@ConsistentStage
@UniquePerformanceSeatWhenActiveStatus
public class ReservationMinimalDto {
    @NotNull(message = "performance can't be null")
    @ExistPerformanceId
    private long performanceId;
    @NotNull(message = "seat can't be null")
    @ExistSeatId
    private long seatId;
    @NotNull(message = "reservation status can't be null")
    private ReservationStatus status;

    public ReservationMinimalDto() {
    }

    public ReservationMinimalDto(long performanceId, long seatId, ReservationStatus status) {
        this.performanceId = performanceId;
        this.seatId = seatId;
        this.status = status;
    }

    public long getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(long performanceId) {
        this.performanceId = performanceId;
    }

    public long getSeatId() {
        return seatId;
    }

    public void setSeatId(long seatId) {
        this.seatId = seatId;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public long getId() {
        return 0;
    }
}

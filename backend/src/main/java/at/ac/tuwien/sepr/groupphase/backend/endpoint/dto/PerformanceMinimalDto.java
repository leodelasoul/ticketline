package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentVenue;
import jakarta.validation.constraints.NotNull;

@ConsistentVenue
public class PerformanceMinimalDto {
    @NotNull(message = "stage cannot be null")
    private long stageId;
    @NotNull(message = "event cannot be null")
    private long eventId;

    public PerformanceMinimalDto() {
    }

    public PerformanceMinimalDto(long stageId, long eventId) {
        this.stageId = stageId;
        this.eventId = eventId;
    }

    public long getStageId() {
        return stageId;
    }

    public void setStageId(long stageId) {
        this.stageId = stageId;
    }

    public long getEventId() {
        return eventId;
    }

    public void setEventId(long eventId) {
        this.eventId = eventId;
    }

}

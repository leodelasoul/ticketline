package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import jakarta.validation.constraints.NotNull;

public class SeatDetailsDto extends SeatWithIdDto {
    @NotNull(message = "sector can't be null")
    private long sectorId;
    @NotNull(message = "Seat type cant be null")
    private SeatType type;

    public SeatDetailsDto() {
    }

    public SeatDetailsDto(long id, long stageId, int columnNumber, int rowNumber, long sectorId, SeatType type) {
        super(id, stageId, columnNumber, rowNumber);
        this.sectorId = sectorId;
        this.type = type;
    }

    public long getSectorId() {
        return sectorId;
    }

    public void setSectorId(long sectorId) {
        this.sectorId = sectorId;
    }

    public SeatType getType() {
        return type;
    }

    public void setType(SeatType type) {
        this.type = type;
    }
}

package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;


public class SeatWithIdDto extends SeatMinimalDto {
    @NotNull
    private long id;

    public SeatWithIdDto() {
    }

    public SeatWithIdDto(long id, long stageId, int columnNumber, int rowNumber) {
        super(stageId, columnNumber, rowNumber);
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}

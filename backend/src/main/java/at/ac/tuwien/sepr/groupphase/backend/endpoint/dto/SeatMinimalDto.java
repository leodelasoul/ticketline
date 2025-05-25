package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumn;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@UniqueStageRowColumn
public class SeatMinimalDto {
    @NotNull(message = "stage can't be null")
    private long stageId;
    @Positive(message = "seat number needs to be positiv")
    @NotNull(message = "Seat number cant be null")
    private int columnNumber;
    @Positive(message = "seat row needs to be positive")
    @NotNull(message = "seat number cant be null")
    private int rowNumber;

    public SeatMinimalDto() {
    }

    public SeatMinimalDto(long stageId, int columnNumber, int rowNumber) {
        this.stageId = stageId;
        this.columnNumber = columnNumber;
        this.rowNumber = rowNumber;
    }

    public int getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    public long getId() {
        return 0;
    }


    public int getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
    }

    public long getStageId() {
        return stageId;
    }

    public void setStageId(long stageId) {
        this.stageId = stageId;
    }

}

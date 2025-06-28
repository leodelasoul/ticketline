package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumnSector;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@UniqueStageRowColumnSector
public class SeatDto {
    private Long id;
    private Integer rowNumber;
    private Integer columnNumber;
    private SeatType type;
    private Long sectorId;
}
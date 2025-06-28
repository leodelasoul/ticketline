package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.validators.ValidationGroups;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistVenueId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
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
public class StageWithSectorsAndSeatsDto {

    private Long id;

    @NotBlank(message = "Name must not be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Name must not be longer than " + MAX_NAME_LENGTH + " characters")
    private String name;

    @ExistVenueId(groups = ValidationGroups.Update.class)
    private Long venueId;

    private String venueName;

    private List<SectorWithSeatsDto> sectors;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SectorWithSeatsDto {
        private Long id;

        @NotBlank(message = "Name must not be blank")
        @Size(max = MAX_NAME_LENGTH, message = "Name must not be longer than " + MAX_NAME_LENGTH + " characters")
        private String name;

        private List<SeatDto> seats;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SeatDto {
        private Long id;
        private Integer rowNumber;
        private Integer columnNumber;
        private SeatType type;
        private Long sectorId;
    }
}
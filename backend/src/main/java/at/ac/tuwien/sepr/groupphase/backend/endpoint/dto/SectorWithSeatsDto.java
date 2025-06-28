package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NAME_LENGTH;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SectorWithSeatsDto {
    private Long id;

    @NotBlank(message = "Name must not be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Name must not be longer than " + MAX_NAME_LENGTH + " characters")
    private String name;

    private List<SeatDto> seats;
}

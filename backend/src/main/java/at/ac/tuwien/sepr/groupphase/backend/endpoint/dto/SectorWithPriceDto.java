package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSectorId;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class SectorWithPriceDto {

    @NotNull(message = "sector id cannot be null")
    @ExistSectorId
    private Long id;

    private String sectorName;

    @NotNull(message = "price cannot be null")
    @Positive(message = "price must be positive")
    @DecimalMin(value = "0.01", message = "price must be at least 0.01")
    private Float price;

}

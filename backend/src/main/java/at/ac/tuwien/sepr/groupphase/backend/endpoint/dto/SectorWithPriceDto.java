package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistSectorId;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
    @DecimalMin(value = "1.00", message = "price must be at least 1 €")
    @DecimalMax(value = "1000000000", message = "price cannot be larger than 1000000000")
    private Float price;

}

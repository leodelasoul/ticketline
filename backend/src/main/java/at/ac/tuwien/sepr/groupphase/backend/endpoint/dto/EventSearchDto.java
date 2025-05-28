package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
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
public class EventSearchDto {

    @Size(max = 50, message = "search can't exceed " + 50 + " characters")
    private String searchTerm;
    private EventType type;
    LocalDate dateAfter;
    LocalDate dateBefore;

    @PositiveOrZero(message = "price must be a positive price")
    private Double priceHigherThan;
    @Min(value = 0, message = "price must be a positive price")
    private Double priceLowerThan;
    private Boolean onlyUpcoming;
}

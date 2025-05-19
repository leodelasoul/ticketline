package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class EventSearchDto {

    @Size(max = 50, message = "search can't exceed " + 50 + " characters")
    private String searchTerm;
    private EventType type;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateAfter;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateBefore;

    @PositiveOrZero(message = "price must be a positive value")
    private Double priceHigherThan;
    @Min(value = 0, message = "price must be a positive value")
    private Double priceLowerThan;

}

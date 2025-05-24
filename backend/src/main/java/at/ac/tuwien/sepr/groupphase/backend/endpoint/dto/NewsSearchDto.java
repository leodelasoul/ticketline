package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class NewsSearchDto {
    @Size(max = 100, message = "search can't exceed {max} characters")
    private String searchTerm;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publishDateAfter;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expirationDateAfter;
}

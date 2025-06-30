package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentSector;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_GENRE_LENGTH;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ConsistentSector
public class PerformanceCreateDto {


    @Future(message = "start time must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startTime;

    @NotNull(message = "id must cannot be null")
    @Positive(message = "duration must be positive")
    @Max(value = 10080, message = "duration cannot be longer than 7 days (10080 minutes)")
    @Min(value = 1, message = "duration must be at least one minute")
    private Integer duration;

    @NotBlank(message = "genre cannot be blank")
    @Size(max = MAX_GENRE_LENGTH, message = "genre cannot exceed " + MAX_GENRE_LENGTH + " characters")
    private String genre;

    @NotNull(message = "stage cannot be null")
    @Valid
    private StageDetailDto stage;

    @NotNull(message = "stage cannot be null")
    @Valid
    private ArtistMinimalDto artist;

    @NotNull(message = "sectors cannot null")
    @NotEmpty(message = "sectors cannot be empty")
    @Valid
    private List<SectorWithPriceDto> sectorsWithPrices;

}

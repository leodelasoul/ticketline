package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ExistEventId;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.MatchingEventDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_ARTICLE_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_SUMMARY_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_TITLE_LENGTH;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@MatchingEventDate
public class NewsCreateDto {

    @NotBlank(message = "Title must not be blank")
    @Size(max = MAX_NEWS_TITLE_LENGTH, message = "Title cannot exceed " + MAX_NEWS_TITLE_LENGTH + " characters")
    private String title;

    @NotBlank(message = "Summary must not be blank")
    @Size(max = MAX_NEWS_SUMMARY_LENGTH, message = "Summary cannot exceed " + MAX_NEWS_SUMMARY_LENGTH + " characters")
    private String summary;

    @NotBlank(message = "Article must not be blank")
    @Size(max = MAX_NEWS_ARTICLE_LENGTH, message = "Article cannot exceed " + MAX_NEWS_ARTICLE_LENGTH + " characters")
    private String article;

    @NotNull(message = "Published date is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime publishDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @NotNull(message = "ExpirationDate is required")
    @Future(message = "The expiration date has to be in the future")
    private LocalDateTime expirationDate;

    @ExistEventId
    private Long eventId;

    private byte[] image;
}

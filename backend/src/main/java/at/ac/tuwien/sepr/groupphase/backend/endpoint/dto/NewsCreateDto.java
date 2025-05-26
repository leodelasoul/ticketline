package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.MatchingEventDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_ARTICLE_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_SUMMARY_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_TITLE_LENGTH;

@MatchingEventDate
public class NewsCreateDto {

    @NotBlank(message = "Article must not be blank")
    @Size(max = MAX_NEWS_ARTICLE_LENGTH, message = "Article cannot exceed " + MAX_NEWS_ARTICLE_LENGTH + " characters")
    private String article;

    @NotNull(message = "Published date is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime publishDate;

    @NotBlank(message = "Summary must not be blank")
    @Size(max = MAX_NEWS_SUMMARY_LENGTH, message = "Summary cannot exceed " + MAX_NEWS_SUMMARY_LENGTH + " characters")
    private String summary;

    @NotBlank(message = "Title must not be blank")
    @Size(max = MAX_NEWS_TITLE_LENGTH, message = "Title cannot exceed " + MAX_NEWS_TITLE_LENGTH + " characters")
    private String title;

    private Long eventId;

    private byte[] image;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @NotNull(message = "ExpirationDate is required")
    @Future(message = "The expiration date has to be in the future")
    private LocalDateTime expirationDate;

    // Constructors
    public NewsCreateDto() {
    }

    public NewsCreateDto(String article, String title, String summary, LocalDateTime publishDate, Long eventId, byte[] image, LocalDateTime expirationDate) {
        this.article = article;
        this.publishDate = publishDate;
        this.summary = summary;
        this.title = title;
        this.eventId = eventId;
        this.image = image;
        this.expirationDate = expirationDate;
    }

    // Getters and Setters
    public String getArticle() {
        return article;
    }

    public void setArticle(String article) {
        this.article = article;
    }

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }
}

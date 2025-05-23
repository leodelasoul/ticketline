package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class NewsListDto {
    private Long id;
    private String title;
    private String summary;
    private LocalDateTime publishDate;
    private String image;

    public NewsListDto() { }

    public NewsListDto(Long id, String title, String summary, LocalDateTime publishDate, String image) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.publishDate = publishDate;
        this.image = image;
    }

    public Long getId() {
        return id;
    }

    public String getImage() {
        return image;
    }

    public String getSummary() {
        return summary;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setPublishDate(LocalDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

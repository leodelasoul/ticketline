package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents News entity in persistent data store.
 */
@Entity
public class News {
    //TODO: set string length
    private static final int MAXTITLELENGHT = 100;
    private static final int MAXSUMMARYLENGHT = 1000;
    private static final int MAXARTICLELENGHT = 20000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAXTITLELENGHT)
    @NotBlank(message = "News Title can't be Blank")
    @Size(max = MAXTITLELENGHT, message = "Title can't exceed " + MAXTITLELENGHT + " characters")
    private String title;

    @Column(nullable = false, length = MAXSUMMARYLENGHT)
    @NotBlank(message = "News summary can't be blank")
    @Size(max = MAXSUMMARYLENGHT, message = "News summary can't exceed " + MAXSUMMARYLENGHT + " characters")
    private String summary;

    @Column(nullable = false, name = "publish_date")
    @FutureOrPresent(message = "News date can't be in the past")
    @NotNull(message = "News date can't be null")
    private LocalDate publishDate;

    @Column(nullable = true, name = "expiration_date")
    private LocalDateTime expirationDate;

    @Column(nullable = false, length = MAXARTICLELENGHT)
    @Size(max = MAXARTICLELENGHT, message = "News article can't exceed " + MAXSUMMARYLENGHT + " characters")
    @NotBlank(message = "News article can't be blank")
    private String article;

    @Lob
    @Column(columnDefinition = "BLOB")
    private byte[] image;

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    private Event event;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public LocalDate getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDate publishDate) {
        this.publishDate = publishDate;
    }

    public String getArticle() {
        return article;
    }

    public void setArticle(String article) {
        this.article = article;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }


    //Constructors
    public News() {
    }

    public News(Long id, String title, String summary, LocalDate publishDate, LocalDateTime expirationDate, String article, byte[] image, Event event) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.publishDate = publishDate;
        this.article = article;
        this.image = image;
        this.event = event;
        this.expirationDate = expirationDate;
    }

    //Mandatory funktion definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        News news = (News) o;
        return Objects.equals(id, news.id) && Objects.equals(title, news.title)
            && Objects.equals(publishDate, news.publishDate) && Objects.equals(event, news.event)
            && Objects.equals(summary, news.summary) && Objects.equals(article, news.article);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, publishDate, event, summary, article);
    }

    @Override
    public String toString() {
        return "News{"
            + "id=" + id
            + ", title='" + title + '\''
            + ", publishDate=" + publishDate
            + ", event=" + event
            + '}';
    }

    //Builder definition
    public static final class NewsBuilder {
        private Long id;
        private String title;
        private String summary;
        private LocalDate publishDate;
        private String article;
        private byte[] image;
        private Event event;
        private LocalDateTime expirationDate;

        private NewsBuilder() {
        }

        public static NewsBuilder aNews() {
            return new NewsBuilder();
        }

        public NewsBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public NewsBuilder withTitle(String title) {
            this.title = title;
            return this;
        }

        public NewsBuilder withSummary(String summary) {
            this.summary = summary;
            return this;
        }

        public NewsBuilder withPublishDate(LocalDate publishDate) {
            this.publishDate = publishDate;
            return this;
        }

        public NewsBuilder withEvent(Event event) {
            this.event = event;
            return this;
        }

        public NewsBuilder withImage(byte[] image) {
            this.image = image;
            return this;
        }

        public NewsBuilder withArticle(String article) {
            this.article = article;
            return this;
        }

        public NewsBuilder withExpirationDate(LocalDateTime expirationDate) {
            this.expirationDate = expirationDate;
            return this;
        }

        public News build() {
            News news = new News();
            news.setId(id);
            news.setTitle(title);
            news.setSummary(summary);
            news.setArticle(article);
            news.setPublishDate(publishDate);
            news.setExpirationDate(expirationDate);
            news.setEvent(event);
            news.setImage(image);
            return news;
        }


    }

}

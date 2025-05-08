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

import java.time.LocalDateTime;
import java.util.Objects;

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
    @NotBlank(message = "News Summary can't be Blank")
    @Size(max = MAXSUMMARYLENGHT, message = "News Summary can't be longer than " + MAXSUMMARYLENGHT + " signs")
    private String summary;

    @Column(nullable = false, name = "publiched_date")
    @FutureOrPresent(message = "News date can't be in Past")
    @NotNull(message = "News date can't be null")
    private LocalDateTime publichedDate;

    @Column(nullable = false, length = MAXARTICLELENGHT)
    @Size(max = MAXARTICLELENGHT, message = "News Article can't be longer than " + MAXSUMMARYLENGHT + " signs")
    @NotBlank(message = "News Article can't be Blank")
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

    public LocalDateTime getPublichedDate() {
        return publichedDate;
    }

    public void setPublichedDate(LocalDateTime publichedDate) {
        this.publichedDate = publichedDate;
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

    //Constructors
    public News() {
    }

    public News(Long id, String title, String summary, LocalDateTime publichedDate, String article, byte[] image, Event event) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.publichedDate = publichedDate;
        this.article = article;
        this.image = image;
        this.event = event;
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
            && Objects.equals(publichedDate, news.publichedDate) && Objects.equals(event, news.event)
            && Objects.equals(summary, news.summary) && Objects.equals(article, news.article);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, publichedDate, event, summary, article);
    }

    @Override
    public String toString() {
        return "News{"
            + "id=" + id
            + ", title='" + title + '\''
            + ", publichedDate=" + publichedDate
            + ", event=" + event
            + '}';
    }

    //Builder definition
    public static final class NewsBuilder {
        private Long id;
        private String title;
        private String summary;
        private LocalDateTime publichedAt;
        private String article;
        private byte[] image;
        private Event event;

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

        public NewsBuilder withPublichedAt(LocalDateTime publichedAt) {
            this.publichedAt = publichedAt;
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

        public News build() {
            News news = new News();
            news.setId(id);
            news.setTitle(title);
            news.setSummary(summary);
            news.setArticle(article);
            news.setPublichedDate(publichedAt);
            news.setEvent(event);
            news.setImage(image);
            return news;

        }


    }

}

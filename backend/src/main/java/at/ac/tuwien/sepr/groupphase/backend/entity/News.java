package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.util.Objects;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_ARTICLE_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_SUMMARY_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_TITLE_LENGTH;

/**
 * Represents News entity in persistent data store.
 */
@Entity
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_NEWS_TITLE_LENGTH)
    private String title;

    @Column(nullable = false, length = MAX_NEWS_SUMMARY_LENGTH)
    private String summary;

    @Column(nullable = false, name = "publish_date")
    private LocalDateTime publishDate;

    @Column(nullable = false, length = MAX_NEWS_ARTICLE_LENGTH)
    private String article;

    @Lob
    @Column(columnDefinition = "BLOB")
    private byte[] image;

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    private Event event;

    @Column(nullable = true, name = "expiration_date")
    private LocalDateTime expirationDate;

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

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDateTime publishDate) {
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

    public News(Long id, String title, String summary, LocalDateTime publishDate, String article, byte[] image, Event event, LocalDateTime expirationDate) {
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
        private LocalDateTime publishDate;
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

        public NewsBuilder withPublishDate(LocalDateTime publishDate) {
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
            news.setEvent(event);
            news.setImage(image);
            news.setExpirationDate(expirationDate);
            return news;
        }


    }

}

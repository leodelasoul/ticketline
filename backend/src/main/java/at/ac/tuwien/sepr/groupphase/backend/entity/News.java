package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_ARTICLE_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_SUMMARY_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_NEWS_TITLE_LENGTH;

/**
 * Represents News entity in persistent data store.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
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


}

package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents SeenNews entity in persistent data store.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Table(name = "seen_news")
public class SeenNews {

    @EmbeddedId
    private SeenNewsId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @ManyToOne
    @MapsId("newsId")
    @JoinColumn(name = "news_id", referencedColumnName = "id", nullable = false)
    private News news;

    public SeenNews(User user, News news) {
        this.user = user;
        this.news = news;
        this.id = SeenNewsId.builder()
            .userId(user.getId())
            .newsId(news.getId())
            .build();
    }

    @Override
    public String toString() {
        return "SeenNews{"
            + "id=" + id
            + '}';
    }

    // Builder definition — mimicking Lombok exactly, but adds logic
    public static class SeenNewsBuilder {
        private User user;
        private News news;

        public SeenNewsBuilder user(User user) {
            this.user = user;
            return this;
        }

        public SeenNewsBuilder news(News news) {
            this.news = news;
            return this;
        }

        public SeenNews build() {
            SeenNews seenNews = new SeenNews();
            seenNews.setUser(user);
            seenNews.setNews(news);
            seenNews.setId(
                SeenNewsId.builder()
                    .newsId(news.getId())
                    .userId(user.getId())
                    .build()
            );
            return seenNews;
        }
    }

    // Factory method to start the builder
    public static SeenNewsBuilder builder() {
        return new SeenNewsBuilder();
    }
}

package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

/**
 * Represents SeenNews entity in persistent data store.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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
        this.id = SeenNewsId.SeenNewsIdBuilder.aSeenNewsId()
            .withUserId(user.getId())
            .withNewsId(news.getId())
            .build();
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
        SeenNews seenNews = (SeenNews) o;
        return Objects.equals(id, seenNews.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "SeenNews{"
            + "id=" + id
            + '}';
    }

    // Factory method (like Lombok)
    public static SeenNewsBuilder builder() {
        return new SeenNewsBuilder();
    }

    // Builder class (like Lombok)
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
                SeenNewsId.SeenNewsIdBuilder.aSeenNewsId()
                    .withUserId(user.getId())
                    .withNewsId(news.getId())
                    .build()
            );
            return seenNews;
        }
    }

}

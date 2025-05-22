package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

/**
 * Represents SeenNews entity in persistent data store.
 */
@Entity
@Table(name = "seen_news")
public class SeenNews {
    @EmbeddedId
    private SeenNewsId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    @NotNull
    private User user;

    @ManyToOne
    @MapsId("newsId")
    @JoinColumn(name = "news_id", referencedColumnName = "id", nullable = false)
    @NotNull
    private News news;

    //Setters and getters
    public SeenNewsId getId() {
        return id;
    }

    public News getNews() {
        return news;
    }

    public void setNews(News news) {
        this.news = news;
        this.id.setNewsId(news.getId());
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        this.id.setUserId(user.getId());
    }

    //Constructors
    public SeenNews() {
    }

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

    //Builder definition
    public static final class SeenNewsBuilder {
        private User user;
        private News news;

        private SeenNewsBuilder() {
        }

        public static SeenNewsBuilder aSeenNews() {
            return new SeenNewsBuilder();
        }

        public SeenNewsBuilder withUser(User user) {
            this.user = user;
            return this;
        }

        public SeenNewsBuilder withNews(News news) {
            this.news = news;
            return this;
        }

        public SeenNews build() {
            SeenNews seenNews = new SeenNews();
            seenNews.id = SeenNewsId.SeenNewsIdBuilder.aSeenNewsId()
                .withUserId(user.getId())
                .withNewsId(news.getId())
                .build();
            seenNews.setUser(user);
            seenNews.setNews(news);

            return seenNews;
        }
    }
}

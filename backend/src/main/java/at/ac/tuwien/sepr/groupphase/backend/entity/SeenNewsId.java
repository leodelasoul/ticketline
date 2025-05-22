package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents combined primary key of SeenNews entity.
 */
@Embeddable
public class SeenNewsId implements Serializable {

    @Column(name = "user_id")
    @NotNull(message = "User Id must be given")
    private Long userId;

    @Column(name = "news_id")
    @NotNull(message = "News Id must be given")
    private Long newsId;

    //Setters and getters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getNewsId() {
        return newsId;
    }

    public void setNewsId(Long newsId) {
        this.newsId = newsId;
    }

    //Constructors
    public SeenNewsId() {
    }

    public SeenNewsId(Long userId, Long newsId) {
        this.userId = userId;
        this.newsId = newsId;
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
        SeenNewsId priceId = (SeenNewsId) o;
        return Objects.equals(userId, priceId.userId) && Objects.equals(newsId, priceId.newsId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, newsId);
    }

    @Override
    public String toString() {
        return "SeenNewsId{"
            + "userId=" + userId
            + ", newsId=" + newsId
            + '}';
    }

    //Builder definition
    public static final class SeenNewsIdBuilder {
        private Long userId;
        private Long newsId;

        private SeenNewsIdBuilder() {
        }

        public static SeenNewsIdBuilder aSeenNewsId() {
            return new SeenNewsIdBuilder();
        }

        public SeenNewsIdBuilder withUserId(Long userId) {
            this.userId = userId;
            return this;
        }

        public SeenNewsIdBuilder withNewsId(Long newsId) {
            this.newsId = newsId;
            return this;
        }

        public SeenNewsId build() {
            SeenNewsId seenNewsId = new SeenNewsId();
            seenNewsId.setUserId(userId);
            seenNewsId.setNewsId(newsId);
            return seenNewsId;
        }
    }


}

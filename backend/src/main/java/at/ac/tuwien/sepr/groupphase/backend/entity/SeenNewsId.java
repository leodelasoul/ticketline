package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents combined primary key of SeenNews entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class SeenNewsId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "news_id", nullable = false)
    private Long newsId;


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

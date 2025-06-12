package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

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
@EqualsAndHashCode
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

    @Column(nullable = false, name = "expiration_date")
    private LocalDateTime expirationDate;

    @Column(nullable = false, length = MAX_NEWS_ARTICLE_LENGTH)
    private String article;

    @Lob
    @Column(columnDefinition = "BLOB")
    @EqualsAndHashCode.Exclude
    private byte[] image;

    @Column(length = MAX_NEWS_ARTICLE_LENGTH)
    @EqualsAndHashCode.Exclude
    private String mimeType;

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id")
    @EqualsAndHashCode.Exclude
    private Event event;

    @OneToMany(mappedBy = "news", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @EqualsAndHashCode.Exclude
    private List<SeenNews> seenNews;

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

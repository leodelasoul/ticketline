package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ENUM_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EVENT_DESCRIPTION_LENGTH;
import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_EVENT_NAME_LENGTH;

/**
 * Represents Event entity in persistent data store.
 */
@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_EVENT_NAME_LENGTH)
    private String name;

    @Column(nullable = false, length = MAX_EVENT_DESCRIPTION_LENGTH)
    private String description;

    @Column(nullable = false, length = MAX_ENUM_LENGTH)
    @Enumerated(EnumType.STRING)
    private EventType type;

    @Lob
    @Column(columnDefinition = "BLOB")
    @EqualsAndHashCode.Exclude
    private byte[] image;

    @Column(length = MAX_EVENT_NAME_LENGTH)
    @EqualsAndHashCode.Exclude
    private String mimeType;

    @ManyToOne
    @JoinColumn(name = "venue_id", referencedColumnName = "id", nullable = false)
    private Venue venue;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @EqualsAndHashCode.Exclude
    private List<Performance> performances;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @EqualsAndHashCode.Exclude
    private List<News> news;

    @Override
    public String toString() {
        return "Event{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", description='" + description + '\''
            + ", type='" + type + '\''
            + ", venue=" + venue
            + '}';
    }
}



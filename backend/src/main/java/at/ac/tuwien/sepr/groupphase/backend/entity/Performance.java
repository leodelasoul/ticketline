package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentVenue;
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
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "performances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class Performance {
    //String Parameters
    //TODO: set string length
    private static final int MAXGENRELENGHT = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "start_time")
    @Future(message = "start time must be in the future")
    @NotNull(message = "start time can't be null")
    private LocalDateTime startTime;

    @Column(nullable = false)
    @Positive(message = "Duration must be positiv")
    @NotNull(message = "Duration can't be null")
    private Integer duration;

    @Column(length = MAXGENRELENGHT)
    @Size(max = MAXGENRELENGHT, message = "Genre cannot exceed " + MAXGENRELENGHT + " characters")
    private String genre;

    @Lob
    @Column(columnDefinition = "BLOB")
    @EqualsAndHashCode.Exclude
    private byte[] image;

    @Column(length = MAXGENRELENGHT)
    @Size(max = MAXGENRELENGHT, message = "File type cannot exceed " + MAXGENRELENGHT + " characters")
    private String mimeType;

    @ManyToOne
    @JoinColumn(name = "stage_id", referencedColumnName = "id", nullable = false)
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id", nullable = false)
    private Event event;

    @ManyToOne
    @JoinColumn(name = "artist_id", referencedColumnName = "id", nullable = false)
    @NotNull
    private Artist artist;

    @OneToMany(mappedBy = "performance", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Price> prices;

    @Override
    public String toString() {
        return "Performance{"
            + "id=" + id
            + ", start time=" + startTime
            + ", duration=" + duration
            + ", genre='" + genre + '\''
            + ", stage=" + stage
            + ", event=" + event
            + ", artist=" + artist
            + '}';
    }
}

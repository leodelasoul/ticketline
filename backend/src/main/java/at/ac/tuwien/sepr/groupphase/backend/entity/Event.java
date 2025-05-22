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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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
    //String Parameters
    //TODO: set string length
    private static final int MAXNAMELENGHT = 100;
    private static final int MAXDESCRIPTIONLENGHT = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAXNAMELENGHT)
    @NotBlank(message = "Event name can't be blank")
    @Size(max = MAXNAMELENGHT, message = "Event name can't exceed " + MAXNAMELENGHT + " characters")
    private String name;

    @Column(nullable = false, length = MAXDESCRIPTIONLENGHT)
    @NotBlank(message = "Event description can't be blank")
    @Size(max = MAXDESCRIPTIONLENGHT, message = "Event name can't exceed " + MAXDESCRIPTIONLENGHT + " characters")
    private String description;

    @Column(nullable = false, length = 20)
    @NotNull(message = "Event type can't be null")
    @Enumerated(EnumType.STRING)
    private EventType type;

    @Lob
    @Column(columnDefinition = "BLOB")
    @EqualsAndHashCode.Exclude
    private byte[] image;

    @Column(length = MAXNAMELENGHT)
    @Size(max = MAXNAMELENGHT, message = "Image Type cannot exceed " + MAXNAMELENGHT + " characters")
    private String mimeType;

    @ManyToOne
    @JoinColumn(name = "venue_id", referencedColumnName = "id", nullable = false)
    private Venue venue;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Performance> performances;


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



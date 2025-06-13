package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.HashSet;
import java.util.Set;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ENUM_LENGTH;

/**
 * Represents Seat entity in persistent data store.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@EqualsAndHashCode
@Table(name = "seats", uniqueConstraints = {
    @UniqueConstraint(name = "UniqueSeatRowAndColumnAndStage", columnNames = {"stage_id", "row_number", "column_number"})
})
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = MAX_ENUM_LENGTH)
    private SeatType type;

    @Column(nullable = false, name = "column_number")
    private Integer columnNumber;

    @Column(nullable = false, name = "row_number")
    private Integer rowNumber;

    @ManyToOne
    @JoinColumn(name = "stage_id", referencedColumnName = "id", nullable = false)
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "sector_id", referencedColumnName = "id", nullable = false)
    private Sector sector;

    @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @BatchSize(size = 30)
    @EqualsAndHashCode.Exclude
    private Set<Reservation> reservations = new HashSet<>();

    @Override
    public String toString() {
        return "Seat{"
            + "id=" + id
            + ", type=" + type
            + ", number=" + columnNumber
            + ", row=" + rowNumber
            + ", stage=" + stage
            + ", sector=" + sector
            + '}';
    }
}
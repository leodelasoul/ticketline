package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

/**
 * Represents Seat entity in persistent data store.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "seats", uniqueConstraints = {
    @UniqueConstraint(name = "UniqueSeatRowAndColumnAndStage", columnNames = {"stage_id", "row_number", "column_number"})
})
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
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


    //Mandatory funktion definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Seat seat = (Seat) o;
        return Objects.equals(id, seat.id) && Objects.equals(rowNumber, seat.rowNumber)
            && Objects.equals(stage, seat.stage) && Objects.equals(columnNumber, seat.columnNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rowNumber, columnNumber, stage);
    }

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

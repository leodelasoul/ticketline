package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.SeatType;
import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.UniqueStageRowColumn;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Objects;

@Entity
@Table(name = "seats", uniqueConstraints = {
    @UniqueConstraint(name = "UniqueSeatRowAndColumnAndStage", columnNames = {"stage_id", "row_number", "column_number"})
})
@UniqueStageRowColumn
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    @NotNull(message = "Seat type cant be null")
    @Enumerated(EnumType.STRING)
    private SeatType type;

    @Column(nullable = false, name = "column_number")
    @Positive(message = "seat number needs to be positiv")
    @NotNull(message = "Seat number cant be null")
    private Integer columnNumber;

    @Column(nullable = false, name = "row_number")
    @Positive(message = "seat row needs to be positive")
    @NotNull(message = "seat number cant be null")
    private Integer rowNumber;

    @ManyToOne
    @JoinColumn(name = "stage_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "stage can't be null")
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "sector_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "sector can't be null")
    private Sector sector;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SeatType getType() {
        return type;
    }

    public void setType(SeatType type) {
        this.type = type;
    }

    public Integer getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(Integer number) {
        this.columnNumber = number;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNumber = rowNumber;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
    }

    //Constructors
    public Seat() {
    }

    public Seat(Long id, SeatType type, Integer columnNumber, Integer rowNumber, Stage stage, Sector sector) {
        this.id = id;
        this.type = type;
        this.columnNumber = columnNumber;
        this.rowNumber = rowNumber;
        this.stage = stage;
        this.sector = sector;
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

    //Builder definition
    public static final class SeatBuilder {
        private Long id;
        private SeatType type;
        private Integer number;
        private Integer row;
        private Stage stage;
        private Sector sector;

        private SeatBuilder() {
        }

        public static SeatBuilder aSeat() {
            return new SeatBuilder();
        }

        public SeatBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public SeatBuilder withType(SeatType type) {
            this.type = type;
            return this;
        }

        public SeatBuilder withNumber(Integer number) {
            this.number = number;
            return this;
        }

        public SeatBuilder withRow(Integer row) {
            this.row = row;
            return this;
        }

        public SeatBuilder withStage(Stage stage) {
            this.stage = stage;
            return this;
        }

        public SeatBuilder withSector(Sector sector) {
            this.sector = sector;
            return this;
        }

        public Seat build() {
            Seat seat = new Seat();
            seat.setId(id);
            seat.setType(type);
            seat.setColumnNumber(number);
            seat.setRowNumber(row);
            seat.setStage(stage);
            seat.setSector(sector);
            return seat;
        }


    }
}

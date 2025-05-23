package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/**
 * Represents Stage entity in persistent data store.
 */
@Entity
@Table(name = "stages")
public class Stage {
    //String Parameters
    //TODO: set string length
    private static final int MAX_NAME_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    @NotBlank(message = "Stage name cannot be blank")
    @Size(max = MAX_NAME_LENGTH, message = "Stage name cannot exceed " + MAX_NAME_LENGTH + " characters")
    private String name;

    @ManyToOne
    @JoinColumn(name = "venue_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "venue can't be null")
    private Venue venue;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    //Constructors
    public Stage() {
    }

    public Stage(Long id, String name, Venue venue) {
        this.id = id;
        this.name = name;
        this.venue = venue;
    }

    //Mandatory function definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Stage stage = (Stage) o;
        return Objects.equals(id, stage.id) && Objects.equals(name, stage.name)
            && Objects.equals(venue, stage.venue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, venue);
    }

    @Override
    public String toString() {
        return "Stage{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", venue=" + venue
            + '}';
    }

    //Builder definition
    public static final class StageBuilder {
        private Long id;
        private String name;
        private Venue venue;

        private StageBuilder() {
        }

        public static StageBuilder aStage() {
            return new StageBuilder();
        }

        public StageBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public StageBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public StageBuilder withVenue(Venue venue) {
            this.venue = venue;
            return this;
        }

        public Stage build() {
            Stage stage = new Stage();
            stage.id = id;
            stage.name = name;
            stage.venue = venue;
            return stage;
        }
    }
}

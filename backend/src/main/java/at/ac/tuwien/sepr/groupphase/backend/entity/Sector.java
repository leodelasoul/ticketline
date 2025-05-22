package at.ac.tuwien.sepr.groupphase.backend.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Objects;

/**
 * Represents Sector entity in persistent data store.
 */
@Entity
@Table(name = "sectors")
public class Sector {
    //String Parameters
    //TODO: set string length
    private static final int MAXNAMELENGHT = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAXNAMELENGHT)
    @NotBlank(message = "Sector name can't be blank")
    @Size(max = MAXNAMELENGHT, message = "Sector name can't exceed " + MAXNAMELENGHT + " characters")
    private String name;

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

    //Constructors
    public Sector() {
    }

    public Sector(Long id, String name) {
        this.id = id;
        this.name = name;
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
        Sector sector = (Sector) o;
        return Objects.equals(id, sector.id) && Objects.equals(name, sector.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Sector{"
            + "id=" + id
            + ", name='" + name
            + '}';
    }

    //Builder definition
    public static final class SectorBuilder {
        private Long id;
        private String name;

        private SectorBuilder() {
        }

        public static SectorBuilder aSector() {
            return new SectorBuilder();
        }

        public SectorBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public SectorBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public Sector build() {
            Sector sector = new Sector();
            sector.setId(id);
            sector.setName(name);
            return sector;
        }
    }
}

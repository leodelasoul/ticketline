package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

/**
 * Represents Venue entity in persistent data store.
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "venues")
public class Venue {
    //String Parameters
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_ADDRESS_LENGTH = 100;
    private static final int MAX_ZIP_CODE_LENGTH = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String street;

    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String city;

    @Column(nullable = false, length = MAX_ADDRESS_LENGTH)
    private String country;

    @Column(nullable = false, length = MAX_ZIP_CODE_LENGTH, name = "zip_code")
    private String zipCode;


    //Mandatory function definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Venue venue = (Venue) o;
        return Objects.equals(id, venue.id) && Objects.equals(street, venue.street)
            && Objects.equals(city, venue.city) && Objects.equals(country, venue.country)
            && Objects.equals(zipCode, venue.zipCode) && Objects.equals(name, venue.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, street, city, country, zipCode, name);
    }

    @Override
    public String toString() {
        return "Venue{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", street='" + street + '\''
            + ", city='" + city + '\''
            + ", country='" + country + '\''
            + ", zipCode='" + zipCode + '\''
            + '}';
    }
}


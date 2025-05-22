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
 * Represents Venue entity in persistent data store.
 */
@Entity
@Table(name = "venues")
public class Venue {
    //String Parameters
    //TODO: set string length
    private static final int MAXNAMELENGHT = 100;
    private static final int MAXADDRESSLENGHT = 100;
    private static final int MAXZIPCODELENGHT = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAXNAMELENGHT)
    @NotBlank(message = "Venue Name can't be blank")
    @Size(max = MAXNAMELENGHT, message = "Venue Name can't exceed " + MAXNAMELENGHT + " characters")
    private String name;

    @Column(nullable = false, length = MAXADDRESSLENGHT)
    @NotBlank(message = "Venue Street can't be blank")
    @Size(max = MAXADDRESSLENGHT, message = "Venue Street can't exceed " + MAXADDRESSLENGHT + " characters")
    private String street;

    @Column(nullable = false, length = MAXADDRESSLENGHT)
    @NotBlank(message = "Venue City can't be blank")
    @Size(max = MAXADDRESSLENGHT, message = "Venue City can't exceed " + MAXADDRESSLENGHT + " characters")
    private String city;

    @Column(nullable = false, length = MAXADDRESSLENGHT)
    @NotBlank(message = "Venue Country can't be blank")
    @Size(max = MAXADDRESSLENGHT, message = "Venue Country can't exceed " + MAXADDRESSLENGHT + " characters")
    private String country;

    @Column(nullable = false, length = MAXZIPCODELENGHT, name = "zip_code")
    @NotBlank(message = "Venue zip code can't be blank")
    @Size(max = MAXZIPCODELENGHT, message = "Venue zip code can't exceed " + MAXZIPCODELENGHT + " characters")
    private String zipCode;

    //Setters and getters
    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    //Constructors
    public Venue() {
    }

    public Venue(Long id, String name, String street, String city, String country, String zipCode) {
        this.id = id;
        this.name = name;
        this.street = street;
        this.city = city;
        this.country = country;
        this.zipCode = zipCode;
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

    //Builder definition
    public static final class VenueBuilder {
        private Long id;
        private String name;
        private String street;
        private String city;
        private String country;
        private String zipCode;

        private VenueBuilder() {
        }

        public static VenueBuilder aVenue() {
            return new VenueBuilder();
        }

        public VenueBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public VenueBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public VenueBuilder withStreet(String street) {
            this.street = street;
            return this;
        }

        public VenueBuilder withCity(String city) {
            this.city = city;
            return this;
        }

        public VenueBuilder withCountry(String country) {
            this.country = country;
            return this;
        }

        public VenueBuilder withZipCode(String zipCode) {
            this.zipCode = zipCode;
            return this;
        }

        public Venue build() {
            Venue venue = new Venue();
            venue.setId(id);
            venue.setName(name);
            venue.setStreet(street);
            venue.setCity(city);
            venue.setCountry(country);
            venue.setZipCode(zipCode);
            return venue;
        }
    }
}


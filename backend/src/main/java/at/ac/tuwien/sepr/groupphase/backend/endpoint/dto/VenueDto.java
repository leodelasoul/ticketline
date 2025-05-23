package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VenueDto {
    @NotNull(message = "Venue ID must not be null")
    private Long id;
    
    @NotBlank(message = "Name must not be blank")
    @Size(max = 255, message = "Name must not be longer than 255 characters")
    private String name;
    
    @NotBlank(message = "Street must not be blank")
    @Size(max = 255, message = "Street must not be longer than 255 characters")
    private String street;
    
    @NotBlank(message = "City must not be blank")
    @Size(max = 255, message = "City must not be longer than 255 characters")
    private String city;
    
    @NotBlank(message = "Country must not be blank")
    @Size(max = 255, message = "Country must not be longer than 255 characters")
    private String country;
    
    @NotBlank(message = "Zip code must not be blank")
    @Size(max = 20, message = "Zip code must not be longer than 20 characters")
    private String zipCode;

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

    @Override
    public String toString() {
        return "VenueDto{"
            + "id=" + id
            + ", name='" + name + "'"
            + ", street='" + street + "'"
            + ", city='" + city + "'"
            + ", country='" + country + "'"
            + ", zipCode='" + zipCode + "'"
            + '}';
    }
}
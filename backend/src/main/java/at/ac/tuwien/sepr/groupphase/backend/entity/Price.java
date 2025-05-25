package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

/**
 * Represents Price entity in persistent data store.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "prices")
public class Price {

    @EmbeddedId
    private PriceId id;

    @Column(nullable = false)
    private Float price;

    @ManyToOne
    @MapsId("sectorId")
    @JoinColumn(name = "sector_id", referencedColumnName = "id", nullable = false)
    private Sector sector;

    @ManyToOne
    @MapsId("performanceId")
    @JoinColumn(name = "performance_id", referencedColumnName = "id", nullable = false)
    private Performance performance;


    //Mandatory funktion definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Price price = (Price) o;
        return Objects.equals(performance, price.performance) && Objects.equals(sector, price.sector)
            && Objects.equals(this.price, price.price) && Objects.equals(id, price.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(performance, sector, price, id);
    }

    @Override
    public String toString() {
        return "Price{"
            + "id=" + id
            + "price='" + price
            + '}';
    }

    // Builder definition — mimicking Lombok exactly
    public static class PriceBuilder {
        private Float price;
        private Sector sector;
        private Performance performance;

        public PriceBuilder price(Float price) {
            this.price = price;
            return this;
        }

        public PriceBuilder sector(Sector sector) {
            this.sector = sector;
            return this;
        }

        public PriceBuilder performance(Performance performance) {
            this.performance = performance;
            return this;
        }

        public Price build() {
            Price priceObject = new Price();
            priceObject.id = PriceId.PriceIdBuilder.aPriceId()
                .withPerformanceId(performance.getId())
                .withSectorId(sector.getId())
                .build();
            priceObject.setPrice(price);
            priceObject.setSector(sector);
            priceObject.setPerformance(performance);
            return priceObject;
        }
    }

    // Factory method to start the builder
    public static PriceBuilder builder() {
        return new PriceBuilder();
    }

}

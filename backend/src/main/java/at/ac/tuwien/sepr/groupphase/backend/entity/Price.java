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

import java.util.Objects;

/**
 * Represents Price entity in persistent data store.
 */
@Entity
@Table(name = "prices")
public class Price {

    @EmbeddedId
    private PriceId id;

    @Column(nullable = false)
    @Positive(message = "Price needs to be positive")
    @NotNull(message = "Price cannot be null")
    private Float price;

    @ManyToOne
    @MapsId("sectorId")
    @JoinColumn(name = "sector_id", referencedColumnName = "id", nullable = false)
    private Sector sector;

    @ManyToOne
    @MapsId("performanceId")
    @JoinColumn(name = "performance_id", referencedColumnName = "id", nullable = false)
    private Performance performance;

    //Setters and getters
    public PriceId getId() {
        return id;
    }

    public Sector getSector() {
        return sector;
    }

    public void setSector(Sector sector) {
        this.sector = sector;
        this.id.setSectorId(sector.getId());
    }

    public Performance getPerformance() {
        return performance;
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
        this.id.setPerformanceId(performance.getId());
    }

    public Float getPrice() {
        return price;
    }

    public void setPrice(Float price) {
        this.price = price;
    }

    //Constructors
    public Price() {
    }

    public Price(Float price, Sector sector, Performance performance) {
        this.price = price;
        this.sector = sector;
        this.performance = performance;
        this.id = PriceId.PriceIdBuilder.aPriceId()
            .withSectorId(sector.getId())
            .withPerformanceId(performance.getId())
            .build();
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

    //Builder definition
    public static final class PriceBuilder {
        private Float price;
        private Sector sector;
        private Performance performance;

        private PriceBuilder() {
        }

        public static PriceBuilder aPrice() {
            return new PriceBuilder();
        }

        public PriceBuilder withPrice(Float price) {
            this.price = price;
            return this;
        }

        public PriceBuilder withSector(Sector sector) {
            this.sector = sector;
            return this;
        }

        public PriceBuilder withPerformance(Performance performance) {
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

}

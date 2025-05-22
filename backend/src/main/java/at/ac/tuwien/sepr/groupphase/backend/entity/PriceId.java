package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents combined primary key of price entity.
 */
@Embeddable
public class PriceId implements Serializable {

    @Column(name = "sector_id")
    @NotNull(message = "Sector Id must be given")
    private Long sectorId;

    @Column(name = "performance_id")
    @NotNull(message = "Performance Id must be given")
    private Long performanceId;

    //Setters and getters
    public Long getSectorId() {
        return sectorId;
    }

    public void setSectorId(Long sectorId) {
        this.sectorId = sectorId;
    }

    public Long getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(Long performanceId) {
        this.performanceId = performanceId;
    }


    //Constructors
    public PriceId() {
    }

    public PriceId(Long sectorId, Long performanceId) {
        this.sectorId = sectorId;
        this.performanceId = performanceId;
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
        PriceId priceId = (PriceId) o;
        return Objects.equals(sectorId, priceId.sectorId) && Objects.equals(performanceId, priceId.performanceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sectorId, performanceId);
    }

    @Override
    public String toString() {
        return "PriceId{"
            + "performance id=" + performanceId
            + "sector id=" + sectorId
            + '}';
    }

    //Builder definition
    public static final class PriceIdBuilder {
        private Long sectorId;
        private Long performanceId;

        private PriceIdBuilder() {
        }

        public static PriceIdBuilder aPriceId() {
            return new PriceIdBuilder();
        }

        public PriceIdBuilder withSectorId(Long sectorId) {
            this.sectorId = sectorId;
            return this;
        }

        public PriceIdBuilder withPerformanceId(Long performanceId) {
            this.performanceId = performanceId;
            return this;
        }

        public PriceId build() {
            PriceId priceId = new PriceId();
            priceId.sectorId = this.sectorId;
            priceId.performanceId = this.performanceId;
            return priceId;
        }
    }


}

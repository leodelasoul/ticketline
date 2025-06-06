package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Represents combined primary key of price entity.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@Builder
@Embeddable
public class PriceId implements Serializable {

    @Column(name = "sector_id")
    @NotNull(message = "Sector Id must be given")
    private Long sectorId;

    @Column(name = "performance_id")
    @NotNull(message = "Performance Id must be given")
    private Long performanceId;

    @Override
    public String toString() {
        return "PriceId{"
            + "performance id=" + performanceId
            + "sector id=" + sectorId
            + '}';
    }
}

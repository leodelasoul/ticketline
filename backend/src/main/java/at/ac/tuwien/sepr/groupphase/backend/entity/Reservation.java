package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.ReservationStatus;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static at.ac.tuwien.sepr.groupphase.backend.common.Constants.MAX_ENUM_LENGTH;

/**
 * Represents Reservation entity in persistent data store.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@Table(name = "reservations", uniqueConstraints = {
    @UniqueConstraint(name = "UniqueNumberAndUser", columnNames = {"number", "user_id"})
})
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = MAX_ENUM_LENGTH)
    private ReservationStatus status;

    //Links all reservation reserved together in one "flow"
    //@Floo will say more about it.
    @Column(nullable = false, name = "number")
    private Long number;

    @ManyToOne
    @JoinColumn(name = "performance_id", referencedColumnName = "id", nullable = false)
    private Performance performance;

    @ManyToOne
    @JoinColumn(name = "seat_id", referencedColumnName = "id", nullable = false)
    private Seat seat;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "order_number", referencedColumnName = "id")
    private Order order;

    @Override
    public String toString() {
        return "Reservation{"
            + "id=" + id
            + ", number=" + number
            + ", status=" + status
            + ", order=" + order
            + ", performance=" + performance
            + ", seat=" + seat
            + ", user=" + user
            + '}';
    }
}
